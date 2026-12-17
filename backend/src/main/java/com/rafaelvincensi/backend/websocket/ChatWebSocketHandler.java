package com.rafaelvincensi.backend.websocket;

import com.rafaelvincensi.backend.channel.Channel;
import com.rafaelvincensi.backend.channel.ChannelService;
import com.rafaelvincensi.backend.exception.UnauthorizedException;
import com.rafaelvincensi.backend.message.Message;
import com.rafaelvincensi.backend.message.MessageService;
import com.rafaelvincensi.backend.message.dto.MessageResponseDTO;
import com.rafaelvincensi.backend.server.ServerMember;
import com.rafaelvincensi.backend.server.ServerMemberRepository;
import com.rafaelvincensi.backend.user.User;
import com.rafaelvincensi.backend.websocket.dto.WsResponseMessageDTO;
import com.rafaelvincensi.backend.websocket.dto.WsSendMessageRequestDTO;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final Map<UUID, WebSocketSession> activeSessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;
    private final MessageService messageService;
    private final ServerMemberRepository serverMemberRepository;
    private final ChannelService channelService;

    public ChatWebSocketHandler(ObjectMapper objectMapper, MessageService messageService, ServerMemberRepository serverMemberRepository, ChannelService channelService) {
        this.objectMapper = objectMapper;
        this.messageService = messageService;
        this.serverMemberRepository = serverMemberRepository;
        this.channelService = channelService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
    UUID userId = (UUID) session.getAttributes().get("userId");

    if (userId != null){
        activeSessions.put(userId, session);
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        UUID userId = (UUID) session.getAttributes().get("userId");

        if (userId != null) {
            activeSessions.remove(userId);
        }
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        UUID senderId = (UUID) session.getAttributes().get("userId");

        try {
            WsSendMessageRequestDTO incoming = objectMapper.readValue(message.getPayload(), WsSendMessageRequestDTO.class);

            switch (incoming.type()) {
                case SEND_MESSAGE -> {
                    Message saved = messageService.sendMessage(incoming.channelId(), senderId, incoming.content());
                    var response = MessageResponseDTO.fromEntity(saved);

                    var wsResponse = new WsResponseMessageDTO(WsOutboundType.NEW_MESSAGE, response);
                    broadcastToServer(incoming.channelId(), wsResponse);
                }

                case UPDATE_MESSAGE -> {
                    Message updated = messageService.updateMessage(incoming.channelId(), senderId, incoming.messageId(), incoming.content());
                    var response = MessageResponseDTO.fromEntity(updated);

                    var wsResponse = new WsResponseMessageDTO(WsOutboundType.MESSAGE_UPDATED, response);
                    broadcastToServer(incoming.channelId(), wsResponse);
                }

                case TYPING -> {

                    Channel channel = channelService.findById(incoming.channelId());
                    boolean isMember = serverMemberRepository.existsByServerIdAndUserId(channel.getServer().getId(), senderId);

                    if (!isMember) {
                        throw new UnauthorizedException("You are not a member of this server!");
                    }

                    broadcastToServer(incoming.channelId(), new WsResponseMessageDTO(WsOutboundType.USER_TYPING, Map.of(
                            "channelId", incoming.channelId(),
                            "userId", senderId)));
                }

                case DELETE_MESSAGE -> {
                    messageService.deleteMessage(senderId, incoming.channelId(), incoming.messageId());
                    broadcastToServer(incoming.channelId(), new WsResponseMessageDTO(WsOutboundType.MESSAGE_DELETED, Map.of(
                            "channelId", incoming.channelId(),
                            "messageId", incoming.messageId())));
                }
            }
        } catch (Exception e) {
            String errorMessage = e.getMessage() != null ? e.getMessage() : "Error with no detailed message";
            System.err.println("Error: " + errorMessage);

            try {
                String json = objectMapper.writeValueAsString(new WsResponseMessageDTO(WsOutboundType.ERROR, Map.of("message", errorMessage)));

                if (session.isOpen()) {
                    session.sendMessage(new TextMessage(json));
                }
            } catch (IOException ex) {
                System.err.println("Error: " + ex.getMessage());
            }
        }
    }

    @Transactional(readOnly = true)
    public void broadcastToServer(UUID channelId, WsResponseMessageDTO payload) throws Exception {

        Channel channel = channelService.findById(channelId);
        UUID serverId = channel.getServer().getId();

        List<ServerMember> members = serverMemberRepository.findAllByServerId(serverId);

        String json = objectMapper.writeValueAsString(payload);

        for (ServerMember member : members) {
            UUID memberUserId = member.getUser().getId();
            WebSocketSession targetSession = activeSessions.get(memberUserId);

            if (targetSession != null && targetSession.isOpen()) {
                targetSession.sendMessage(new TextMessage(json));
            }
        }
    }

}
