package com.rafaelvincensi.backend.channel.dto;

import com.rafaelvincensi.backend.channel.ChannelType;
import jakarta.validation.constraints.Size;

public record UpdateChannelRequestDTO(

        @Size(min = 2, max = 16, message = "Channel name must be between 2 and 16 characters!")
        String name,
        ChannelType type
) {}
