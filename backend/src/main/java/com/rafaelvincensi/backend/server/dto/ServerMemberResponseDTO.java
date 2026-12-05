package com.rafaelvincensi.backend.server.dto;

import com.rafaelvincensi.backend.server.ServerMember;
import com.rafaelvincensi.backend.server.ServerRole;

import java.time.Instant;
import java.util.UUID;

public record ServerMemberResponseDTO(
        UUID userId,
        String username,
        String name,
        ServerRole role,
        Instant joinedAt
) {
    public static ServerMemberResponseDTO fromEntity(ServerMember member){
        return new ServerMemberResponseDTO(member.getUser().getId(),
        member.getUser().getUsername(),
        member.getUser().getName(),
        member.getRole(),
        member.getJoinedAt());
    }
}
