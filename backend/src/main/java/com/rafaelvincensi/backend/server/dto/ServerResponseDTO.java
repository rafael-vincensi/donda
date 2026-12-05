package com.rafaelvincensi.backend.server.dto;

import com.rafaelvincensi.backend.server.Server;

import java.time.Instant;
import java.util.UUID;

public record ServerResponseDTO (
    UUID id,
    String name,
    String inviteCode,
    UUID ownerId,
    int maxMembers,
    Instant createdAt
){
    public static ServerResponseDTO fromEntity(Server server){
        return new ServerResponseDTO(
                server.getId(),
                server.getName(),
                server.getInviteCode(),
                server.getOwner().getId(),
                server.getMaxMembers(),
                server.getCreatedAt()
        );
    }
}
