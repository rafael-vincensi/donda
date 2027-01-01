package com.rafaelvincensi.backend.user;

import com.rafaelvincensi.backend.user.dto.UpdateUserRequestDTO;
import com.rafaelvincensi.backend.user.dto.UserResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PatchMapping()
    public ResponseEntity<UserResponseDTO> updateUserProfile(@RequestPart("data") @Valid UpdateUserRequestDTO request, @RequestPart(value = "file", required = false) MultipartFile file, @AuthenticationPrincipal User user) {
        User updatedUser = userService.updateUserProfile(request, user.getId(), file);
        var response = UserResponseDTO.fromEntity(updatedUser);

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
