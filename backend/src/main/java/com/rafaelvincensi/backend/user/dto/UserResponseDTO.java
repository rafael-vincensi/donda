package com.rafaelvincensi.backend.user.dto;

import com.rafaelvincensi.backend.user.User;

import java.util.UUID;

public record UserResponseDTO(
        UUID id,
        String username,
        String name,
        String email,
        String bio,
        String avatarUrl
){
    public static UserResponseDTO fromEntity(User user){
       return new UserResponseDTO(
               user.getId(),
               user.getUsername(),
               user.getName(),
               user.getEmail(),
               user.getBio(),
               user.getAvatarUrl()
       );
    }
}
