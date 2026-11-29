package com.rafaelvincensi.backend.user.dto;

import jakarta.validation.constraints.Size;

public record UpdateUserRequestDTO(
        @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
        String username,

        @Size(max = 20, message = "Your name can have a maximum of 20 characters!")
        String name,

        @Size(max = 200, message = "Bio cannot exceed 200 characters")
        String bio
) {}
