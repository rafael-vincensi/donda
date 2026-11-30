package com.rafaelvincensi.backend.user;

import com.rafaelvincensi.backend.user.dto.CreateUserRequestDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("Should create user successfully")
    void shouldCreateUserSuccessfully(){
        CreateUserRequestDTO request = new CreateUserRequestDTO("rafinhagoat", "rafinha GOAT", "rafinhagoat@gmail.com", "rafinhagoat123");

        when(userRepository.existsByEmail(request.email())).thenReturn(false);
        when(userRepository.existsByUsername(request.username())).thenReturn(false);
        when(passwordEncoder.encode(request.password())).thenReturn("encoded pass");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User createdUser = userService.createUser(request);

        assertNotNull(createdUser);

        assertEquals("rafinhagoat", createdUser.getUsername());
        assertEquals("rafinha GOAT", createdUser.getName());
        assertEquals("rafinhagoat@gmail.com", createdUser.getEmail());
        assertEquals("encoded pass", createdUser.getPasswordHash());
        assertNotNull(createdUser.getCreatedAt());

        verify(userRepository, times(1)).existsByEmail(request.email());
        verify(userRepository, times(1)).existsByUsername(request.username());
        verify(passwordEncoder, times(1)).encode(request.password());
        verify(userRepository, times(1)).save(any(User.class));


    }
}
