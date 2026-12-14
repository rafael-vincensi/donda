package com.rafaelvincensi.backend.message;

import com.rafaelvincensi.backend.channel.Channel;
import com.rafaelvincensi.backend.channel.ChannelService;
import com.rafaelvincensi.backend.channel.ChannelType;
import com.rafaelvincensi.backend.exception.NotFoundException;
import com.rafaelvincensi.backend.exception.UnauthorizedException;
import com.rafaelvincensi.backend.exception.VoiceChannelTextMessageException;
import com.rafaelvincensi.backend.server.ServerMemberRepository;
import com.rafaelvincensi.backend.user.User;
import com.rafaelvincensi.backend.user.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final ChannelService channelService;
    private final UserService userService;
    private final ServerMemberRepository serverMemberRepository;

    public MessageService(MessageRepository messageRepository, ChannelService channelService, UserService userService, ServerMemberRepository serverMemberRepository) {
        this.messageRepository = messageRepository;
        this.channelService = channelService;
        this.userService = userService;
        this.serverMemberRepository = serverMemberRepository;
    }

    @Transactional
    public Message sendMessage(UUID channelId, UUID userId, String content){

        if (content == null || content.isBlank()){
            throw new IllegalArgumentException("The message content cannot be empty or contain only spaces!");
        }

        Channel channel = channelService.findById(channelId);

        boolean isMember = serverMemberRepository.existsByServerIdAndUserId(channel.getServer().getId(), userId);

        User user = userService.findUserById(userId);

        if (!isMember){
            throw new UnauthorizedException("You are not a member of this server!");
        }

        if (channel.getType().equals(ChannelType.VOICE)){
            throw new VoiceChannelTextMessageException("You cannot send text messages in voice channels!");
        }

        Message message = new Message();
        message.setAuthor(user);
        message.setChannel(channel);
        message.setContent(content.trim());
        message.setCreatedAt(Instant.now());

        return messageRepository.save(message);
    }

    public Message findById(UUID messageId){
        return messageRepository.findById(messageId)
                .orElseThrow(() -> new NotFoundException("Message not found!"));
    }

    @Transactional
    public Message updateMessage(UUID channelId, UUID userId, UUID messageId, String newContent) {
        Message message = findById(messageId);

        if (!channelId.equals(message.getChannel().getId())) {
            throw new NotFoundException("Message not found in this channel!");
        }

        if (!userId.equals(message.getAuthor().getId())) {
            throw new UnauthorizedException("You can only edit your own messages!");
        }

        if (newContent != null && !newContent.isBlank()) {
            message.setContent(newContent.trim());
        }

        message.setUpdatedAt(Instant.now());

        return messageRepository.save(message);
    }

    public Page<Message> listMessages(UUID channelId, UUID userId, Pageable pageable){
        Channel channel = channelService.findById(channelId);

        boolean isMember = serverMemberRepository.existsByServerIdAndUserId(channel.getServer().getId(), userId);

        if (!isMember){
            throw new UnauthorizedException("You are not a member of this server!");
        }

        return messageRepository.findAllByChannelIdOrderByCreatedAtDesc(channelId, pageable);
    }

    @Transactional
    public void deleteMessage(UUID userId, UUID channelId, UUID messageId){
        Message message = findById(messageId);
        Channel channel = channelService.findById(channelId);

        boolean isAuthor = userId.equals(message.getAuthor().getId());
        boolean isOwner = userId.equals(channel.getServer().getOwner().getId());
        boolean isMember = serverMemberRepository.existsByServerIdAndUserId(channel.getServer().getId(), userId);

        if (!isMember){
            throw new UnauthorizedException("You are not a member of this server!");
        }

        if (!message.getChannel().getId().equals(channelId)){
            throw new NotFoundException("Message not found in this channel!");
        }

        if (!isOwner && !isAuthor){
            throw new UnauthorizedException("You can only delete your own messages!");
        }

        messageRepository.delete(message);
    }


}
