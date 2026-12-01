package com.rafaelvincensi.backend.auth;

import com.rafaelvincensi.backend.auth.dto.LoginRequestDTO;
import com.rafaelvincensi.backend.auth.dto.LoginResponseDTO;
import com.rafaelvincensi.backend.user.User;
import com.rafaelvincensi.backend.user.UserService;
import com.rafaelvincensi.backend.user.dto.CreateUserRequestDTO;
import com.rafaelvincensi.backend.user.dto.UserResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final AuthService authService;

    public AuthController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> createUser(@RequestBody CreateUserRequestDTO request){
        User newUser = userService.createUser(request);
        var response = UserResponseDTO.fromEntity(newUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody LoginRequestDTO request){
        LoginResponseDTO response = new LoginResponseDTO(authService.login(request));

        return ResponseEntity.ok(response);
    }
}
