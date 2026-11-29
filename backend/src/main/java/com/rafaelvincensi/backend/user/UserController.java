package com.rafaelvincensi.backend.user;

import com.rafaelvincensi.backend.user.dto.CreateUserRequestDTO;
import com.rafaelvincensi.backend.user.dto.UserResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponseDTO> createUser(CreateUserRequestDTO request){
        User newUser = userService.createUser(request);
        var response = UserResponseDTO.fromEntity(newUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

}
