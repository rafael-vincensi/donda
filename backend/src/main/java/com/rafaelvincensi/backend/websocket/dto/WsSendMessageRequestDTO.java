package com.rafaelvincensi.backend.websocket.dto;

import com.rafaelvincensi.backend.websocket.WsEventType;

import java.util.UUID;

public record WsSendMessageRequestDTO(
        WsEventType type,
        UUID channelId,
        UUID messageId,
        String content
) {
}
