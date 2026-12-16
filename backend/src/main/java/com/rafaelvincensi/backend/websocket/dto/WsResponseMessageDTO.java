package com.rafaelvincensi.backend.websocket.dto;

import com.rafaelvincensi.backend.websocket.WsOutboundType;

public record WsResponseMessageDTO(
        WsOutboundType type,
        Object data
) {}
