package com.rafaelvincensi.backend.exception.dto;

import java.time.LocalDateTime;

public record ErrorDetails(
        int status,
        String message,
        LocalDateTime timestamp
) {}
