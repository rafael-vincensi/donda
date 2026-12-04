package com.rafaelvincensi.backend.server.dto;

import jakarta.validation.constraints.Size;

public record UpdateServerRequestDTO(

        @Size(min = 2, max = 26, message = "Server name must be between 2 and 26 characters!")
        String name
){}
