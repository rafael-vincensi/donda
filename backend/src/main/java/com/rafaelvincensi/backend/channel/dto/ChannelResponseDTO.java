package com.rafaelvincensi.backend.channel.dto;

import com.rafaelvincensi.backend.channel.Channel;
import com.rafaelvincensi.backend.channel.ChannelType;

import java.time.Instant;
import java.util.UUID;

public record ChannelResponseDTO(
        UUID id,
        String name,
        ChannelType type,
        UUID serverId,
        Instant createdAt
) {
    public static ChannelResponseDTO fromEntity(Channel channel){
        return new ChannelResponseDTO(
                channel.getId(),
                channel.getName(),
                channel.getType(),
                channel.getServer().getId(),
                channel.getCreatedAt()
        );
    }

}
