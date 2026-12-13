package com.rafaelvincensi.backend.channel;

import com.rafaelvincensi.backend.channel.dto.CreateChannelRequestDTO;
import com.rafaelvincensi.backend.channel.dto.UpdateChannelRequestDTO;
import com.rafaelvincensi.backend.exception.MinimumChannelsException;
import com.rafaelvincensi.backend.exception.NotFoundException;
import com.rafaelvincensi.backend.exception.UnauthorizedException;
import com.rafaelvincensi.backend.message.MessageRepository;
import com.rafaelvincensi.backend.server.Server;
import com.rafaelvincensi.backend.server.ServerMemberRepository;
import com.rafaelvincensi.backend.server.ServerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class ChannelService {

    private final ChannelRepository channelRepository;
    private final ServerService serverService;
    private final ServerMemberRepository serverMemberRepository;
    private final MessageRepository messageRepository;

    public ChannelService(ChannelRepository channelRepository, ServerService serverService, ServerMemberRepository serverMemberRepository, MessageRepository messageRepository) {
        this.channelRepository = channelRepository;
        this.serverService = serverService;
        this.serverMemberRepository = serverMemberRepository;
        this.messageRepository = messageRepository;
    }

    @Transactional
    public Channel createChannel(UUID serverId, UUID userId, CreateChannelRequestDTO request){
        Server server = serverService.findById(serverId);

        UUID ownerId = null;
        if (server.getOwner() != null){
            ownerId = server.getOwner().getId();
        }

        if (userId == null || ownerId == null || !userId.equals(ownerId)){
            throw new UnauthorizedException("Only the server owner can perform this action");
        }

        Channel channel = new Channel();
        channel.setName(request.name().trim());
        channel.setServer(server);
        channel.setType(request.type());
        channel.setCreatedAt(Instant.now());

        return channelRepository.save(channel);
    }

    public Channel findById(UUID channelId){
        return channelRepository.findById(channelId)
                .orElseThrow(() -> new NotFoundException("Channel not found!"));
    }

    public List<Channel> listChannels(UUID serverId, UUID userId){
        boolean isMember = serverMemberRepository.existsByServerIdAndUserId(serverId, userId);

        if (!isMember) {
            throw new UnauthorizedException("You are not a member of this server!");
        }

        return channelRepository.findAllByServerIdOrderByCreatedAtAsc(serverId);
    }

    @Transactional
    public Channel updateChannel(UUID channelId, UUID serverId, UUID userId, UpdateChannelRequestDTO request){
        Server server = serverService.findById(serverId);

        Channel channel = channelRepository.findById(channelId)
                .orElseThrow(() -> new NotFoundException("Channel not found!"));

        if (!serverId.equals(channel.getServer().getId())){
            throw new NotFoundException("Channel not found in this server!");
        }

        if (!userId.equals(server.getOwner().getId())) {
            throw new UnauthorizedException("Only the server owner can perform this action!");
        }

        if (request.name() != null && !request.name().isBlank()) {
            channel.setName(request.name());
        }

        channel.setUpdatedAt(Instant.now());

        return channelRepository.save(channel);
    }

    @Transactional
    public void deleteChannel(UUID serverId, UUID channelId, UUID userId){
        Channel channel = findById(channelId);
        Server server = channel.getServer();
        long countChannel = channelRepository.countByServerId(serverId);

        if (!serverId.equals(server.getId())){
            throw new NotFoundException("Channel not found in this server!");
        }

        if (!userId.equals(server.getOwner().getId())){
            throw new UnauthorizedException("Only the server owner can perform this action!");
        }

        if (countChannel <= 1) {
            throw new MinimumChannelsException("A server must have at least one channel!");
        }

        messageRepository.deleteAllByChannelId(channelId);
        channelRepository.delete(channel);
    }
}
