package com.rafaelvincensi.backend.channel.dto;

import com.rafaelvincensi.backend.channel.ChannelType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateChannelRequestDTO(

        @NotBlank(message = "Channel name cannot be empty!")
        @Size(min = 2, max = 16, message = "Channel name must be between 2 and 16 characters!")
        String name,

        @NotNull(message = "Channel type cannot be empty!")
        ChannelType type
) {}
