package com.rafaelvincensi.backend.message.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SendMessageRequestDTO(

        @NotBlank(message = "Message content cannot be empty")
        @Size(max = 2000)
        String content
) {}
