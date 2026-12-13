package com.rafaelvincensi.backend.exception.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateMessageRequestDTO(

        @NotBlank
        @Size(max = 2000)
        String content
){}
