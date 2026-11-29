package com.rafaelvincensi.backend.user;

import com.rafaelvincensi.backend.exception.ConflictException;
import com.rafaelvincensi.backend.user.dto.CreateUserRequestDTO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User createUser(CreateUserRequestDTO request){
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
}
