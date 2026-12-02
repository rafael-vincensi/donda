package com.rafaelvincensi.backend.auth.dto;

public record LoginResponseDTO(
        String token,
        String refreshToken
) {
}
