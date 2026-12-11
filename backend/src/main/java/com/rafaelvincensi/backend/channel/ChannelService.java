package com.rafaelvincensi.backend.channel;

import com.rafaelvincensi.backend.channel.dto.CreateChannelRequestDTO;
import com.rafaelvincensi.backend.exception.NotFoundException;
import com.rafaelvincensi.backend.exception.UnauthorizedException;
import com.rafaelvincensi.backend.server.Server;
import com.rafaelvincensi.backend.server.ServerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class ChannelService {

    private final ChannelRepository channelRepository;
    private final ServerService serverService;

    public ChannelService(ChannelRepository channelRepository, ServerService serverService) {
        this.channelRepository = channelRepository;
        this.serverService = serverService;
    }

    @Transactional
    public Channel createChannel(UUID serverId, UUID userId, CreateChannelRequestDTO request){
        Server server = serverService.findById(serverId);

        if (!userId.equals(server.getOwner().getId())){
            throw new UnauthorizedException("Only the server owner can perform this action");
        }

        Channel channel = new Channel();
        channel.setName(request.name());
        channel.setServer(server);
        channel.setType(request.type());
        channel.setCreatedAt(Instant.now());

        return channelRepository.save(channel);
    }

    public Channel findById(UUID channelId){
        return channelRepository.findById(channelId)
                .orElseThrow(() -> new NotFoundException("Channel not found!"));
    }
}
