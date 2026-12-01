package com.rafaelvincensi.backend;

import com.rafaelvincensi.backend.auth.dto.LoginRequestDTO;
import com.rafaelvincensi.backend.exception.NotFoundException;
import com.rafaelvincensi.backend.exception.UnauthorizedException;
import com.rafaelvincensi.backend.token.TokenService;
import com.rafaelvincensi.backend.user.User;
import com.rafaelvincensi.backend.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    public String login(LoginRequestDTO request){
        var user = userRepository.findUserByEmail(request.email())
                .orElseThrow(() -> new NotFoundException("Invalid email or password."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())){
            throw new UnauthorizedException("Invalid email or password.");
        }

        return tokenService.generateToken(user);
    }
}
