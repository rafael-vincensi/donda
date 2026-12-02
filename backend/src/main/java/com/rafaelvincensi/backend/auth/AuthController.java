package com.rafaelvincensi.backend.auth;

import com.rafaelvincensi.backend.auth.dto.LoginRequestDTO;
import com.rafaelvincensi.backend.auth.dto.LoginResponseDTO;
import com.rafaelvincensi.backend.auth.dto.RefreshTokenRequestDTO;
import com.rafaelvincensi.backend.token.RefreshToken;
import com.rafaelvincensi.backend.token.TokenService;
import com.rafaelvincensi.backend.user.User;
import com.rafaelvincensi.backend.user.UserService;
import com.rafaelvincensi.backend.user.dto.CreateUserRequestDTO;
import com.rafaelvincensi.backend.user.dto.UserResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.sql.Ref;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;
    private final TokenService tokenService;

    public AuthController(UserService userService, AuthService authService, TokenService tokenService) {
        this.userService = userService;
        this.authService = authService;
        this.tokenService = tokenService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> createUser(@RequestBody CreateUserRequestDTO request){
        User newUser = userService.createUser(request);
        var response = UserResponseDTO.fromEntity(newUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody @Valid LoginRequestDTO request){
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponseDTO> refreshToken(@RequestBody @Valid RefreshTokenRequestDTO request){
        RefreshToken rawToken = tokenService.verifyRefreshToken(request.refreshToken());
        User user = rawToken.getUser();

        String newAccessToken = tokenService.generateToken(user);
        String newRefreshToken = tokenService.refreshToken(user);
        var response = new LoginResponseDTO(newAccessToken, newRefreshToken);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody @Valid RefreshTokenRequestDTO request){
        tokenService.revokeRefreshToken(request.refreshToken());

        return ResponseEntity.noContent().build();
    }
}
