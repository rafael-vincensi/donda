package com.rafaelvincensi.backend.server.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateServerRequestDTO(

        @NotBlank(message = "Server name cannot be empty!")
        @Size(min = 2, max = 26, message = "Server name must be between 2 and 26 characters!")
        String name
) {
}
