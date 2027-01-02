package com.rafaelvincensi.backend.server.dto;

import com.rafaelvincensi.backend.server.Server;

import java.time.Instant;
import java.util.UUID;

public record ServerResponseDTO (
    UUID id,
    String name,
    String inviteCode,
    UUID ownerId,
    long membersCount,
    int maxMembers,
    Instant createdAt,
    String iconUrl
){
    public static ServerResponseDTO fromEntity(Server server, long membersCount){
        return new ServerResponseDTO(
                server.getId(),
                server.getName(),
                server.getInviteCode(),
                server.getOwner().getId(),
                membersCount,
                server.getMaxMembers(),
                server.getCreatedAt(),
                server.getIconUrl()
        );
    }
    public static ServerResponseDTO fromEntity(Server server) {
        return fromEntity(server, 0L);
    }
}
