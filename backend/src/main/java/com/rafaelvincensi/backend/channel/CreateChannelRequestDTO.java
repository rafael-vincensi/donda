package com.rafaelvincensi.backend.channel;

public record CreateChannelRequestDTO(
        String name,
        ChannelType type
) {}
