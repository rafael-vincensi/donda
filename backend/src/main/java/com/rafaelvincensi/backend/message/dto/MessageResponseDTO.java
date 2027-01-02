package com.rafaelvincensi.backend.message.dto;

import com.rafaelvincensi.backend.message.Message;

import java.time.Instant;
import java.util.UUID;

public record MessageResponseDTO(
        UUID id,
        String content,
        String authorUsername,
        String authorName,
        String authorAvatar,
        UUID channelId,
        Instant createdAt,
        Instant updatedAt
) {
    public static MessageResponseDTO fromEntity(Message message){
        return new MessageResponseDTO(
                message.getId(),
                message.getContent(),
                message.getAuthor().getUsername(),
                message.getAuthor().getName(),
                message.getAuthor().getAvatarUrl(),
                message.getChannel().getId(),
                message.getCreatedAt(),
                message.getUpdatedAt()
        );
    }
}
