package com.rafaelvincensi.backend.user;

import com.rafaelvincensi.backend.config.cloudinary.CloudinaryService;
import com.rafaelvincensi.backend.config.cloudinary.UploadResult;
import com.rafaelvincensi.backend.exception.ConflictException;
import com.rafaelvincensi.backend.exception.InvalidImageException;
import com.rafaelvincensi.backend.exception.NotFoundException;
import com.rafaelvincensi.backend.user.dto.CreateUserRequestDTO;
import com.rafaelvincensi.backend.user.dto.UpdateUserRequestDTO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CloudinaryService cloudinaryService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, CloudinaryService cloudinaryService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.cloudinaryService = cloudinaryService;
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
    public User updateUserProfile(UpdateUserRequestDTO request, UUID userId, MultipartFile file) {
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

        if (file != null && !file.isEmpty()){
            UploadResult newAvatar = cloudinaryService.upload(file, "avatars", user.getId());
            user.setAvatarUrl(newAvatar.url());
        }

        if (request.name() != null && !request.name().isBlank()) {
            user.setName(request.name());
        }

        if (request.bio() != null) {
            user.setBio(request.bio().trim());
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
