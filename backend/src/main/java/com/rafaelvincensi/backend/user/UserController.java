package com.rafaelvincensi.backend.user;

import com.rafaelvincensi.backend.user.dto.UpdateUserRequestDTO;
import com.rafaelvincensi.backend.user.dto.UserResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PatchMapping("/{userId}")
    public ResponseEntity<UserResponseDTO> updateUserProfile(@RequestBody UpdateUserRequestDTO request, @PathVariable UUID userId) {
        User updateUser = userService.updateUserProfile(request, userId);
        var response = UserResponseDTO.fromEntity(updateUser);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponseDTO> findUserById(@PathVariable UUID userId) {
        User user = userService.findUserById(userId);
        var response = UserResponseDTO.fromEntity(user);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<UserResponseDTO> findUserByUsername(@PathVariable String username) {
        User user = userService.findUserByUsername(username);
        var response = UserResponseDTO.fromEntity(user);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> me(@AuthenticationPrincipal User user){
        var response = UserResponseDTO.fromEntity(user);

        return ResponseEntity.ok(response);
    }
}
