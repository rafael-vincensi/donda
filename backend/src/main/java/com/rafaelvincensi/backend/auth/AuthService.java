package com.rafaelvincensi.backend.auth;

import com.rafaelvincensi.backend.auth.dto.LoginRequestDTO;
import com.rafaelvincensi.backend.auth.dto.LoginResponseDTO;
import com.rafaelvincensi.backend.exception.NotFoundException;
import com.rafaelvincensi.backend.exception.UnauthorizedException;
import com.rafaelvincensi.backend.token.TokenService;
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

    public LoginResponseDTO login(LoginRequestDTO request){
        var user = userRepository.findUserByEmail(request.email())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password."));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())){
            throw new UnauthorizedException("Invalid email or password.");
        }

        String accessToken = tokenService.generateToken(user);
        String refreshToken = tokenService.refreshToken(user);

        return new LoginResponseDTO(accessToken, refreshToken);
    }
}
