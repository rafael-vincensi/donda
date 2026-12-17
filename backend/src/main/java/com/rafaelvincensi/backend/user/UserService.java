package com.rafaelvincensi.backend.user;

import com.rafaelvincensi.backend.exception.ConflictException;
import com.rafaelvincensi.backend.exception.NotFoundException;
import com.rafaelvincensi.backend.user.dto.CreateUserRequestDTO;
import com.rafaelvincensi.backend.user.dto.UpdateUserRequestDTO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User createUser(CreateUserRequestDTO request) {
        var existsByEmail = userRepository.existsByEmail(request.email());
        var existsByUsername = userRepository.existsByUsername(request.username());

        if (existsByEmail) {
            throw new ConflictException("Email already exists!");
        }

        if (existsByUsername) {
            throw new ConflictException("Username already exists!");
        }

        String passHash = passwordEncoder.encode(request.password());

        User newUser = new User();
        newUser.setUsername(request.username());
        newUser.setName(request.name());
        newUser.setEmail(request.email());
        newUser.setPasswordHash(passHash);
        newUser.setCreatedAt(LocalDateTime.now());

        return userRepository.save(newUser);
    }

    @Transactional
    public User updateUserProfile(UpdateUserRequestDTO request, UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found!"));

        if (request.username() != null && !request.username().isBlank()) {
            userRepository.findUserByUsername(request.username())
                    .ifPresent(existingUser -> {
                        if (!user.getId().equals(existingUser.getId())) {
                            throw new ConflictException("Username already exists!");
                        }
                    });
            user.setUsername(request.username());
        }

        if (request.name() != null && !request.name().isBlank()) {
            user.setName(request.name());
        }

        if (request.bio() != null && !request.bio().isBlank()) {
            user.setBio(request.bio());
        }
        user.setUpdatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    public User findUserByUsername(String username) {
        return userRepository.findUserByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found!"));
    }

    public User findUserByEmail(String email) {
        return userRepository.findUserByEmail(email)
                .orElseThrow(() -> new NotFoundException("User not found!"));
    }

    public User findUserById(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found!"));
    }

}
