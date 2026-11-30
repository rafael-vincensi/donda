package com.rafaelvincensi.backend.user;

import com.rafaelvincensi.backend.exception.ConflictException;
import com.rafaelvincensi.backend.exception.NotFoundException;
import com.rafaelvincensi.backend.user.dto.CreateUserRequestDTO;
import com.rafaelvincensi.backend.user.dto.UpdateUserRequestDTO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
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
    void shouldCreateUserSuccessfully() {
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

    @Test
    @DisplayName("Should throw ConflictException when email already exists")
    void shouldThrowConflictExceptionWhenEmailAlreadyExists(){
    CreateUserRequestDTO request = new CreateUserRequestDTO("frank ocean", "blonded", "rafinhagoat@gmail.com", "pass");

    when(userRepository.existsByEmail(request.email())).thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> userService.createUser(request)
        );

        assertEquals("Email already exists!", exception.getMessage());

        verify(userRepository, times(1)).existsByEmail(request.email());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw ConflictException when username already exists")
    void shouldThrowConflictExceptionWhenUsernameAlreadyExists(){
        CreateUserRequestDTO request = new CreateUserRequestDTO("igor", "tyler, the creator", "feliciathegoat@gmail.com", "pass");

        when(userRepository.existsByUsername(request.username())).thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> userService.createUser(request)
        );

        assertEquals("Username already exists!", exception.getMessage());

        verify(userRepository, times(1)).existsByUsername(request.username());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should update user profile successfully")
    void updateUserProfileSuccessfully(){
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("ye");
        user.setName("Rocky");
        user.setBio("white ferrari");

        UpdateUserRequestDTO request = new UpdateUserRequestDTO("donda", "ye", "bully");

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(userRepository.findUserByUsername(request.username())).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User updatedUser = userService.updateUserProfile(request, user.getId());

        assertNotNull(updatedUser);
        assertEquals("donda", updatedUser.getUsername());
        assertEquals("ye", updatedUser.getName());
        assertNotNull("bully", updatedUser.getBio());
        assertNotNull(updatedUser.getUpdatedAt());

        verify(userRepository, times(1)).findById(user.getId());
        verify(userRepository, times(1)).findUserByUsername(request.username());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw NotFoundException when user not found to update profile")
    void shouldThrowNotFoundExceptionWhenUserNotFoundToFoundToUpdateUserProfile(){
        UUID userId = UUID.randomUUID();

        UpdateUserRequestDTO request = new UpdateUserRequestDTO("frank ocean", "OCTANE", null);

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> userService.updateUserProfile(request, userId)
        );

        assertEquals("User not found!", exception.getMessage());

        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should throw ConflictException when username already exists to update user profile")
    void shouldThrowConflictExceptionWhenUsernameAlreadyExistsToUpdateUserProfile(){
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUsername("stevelacy");

        User userUpdate = new User();
        userUpdate.setId(UUID.randomUUID());
        userUpdate.setUsername("childishgambino");

        UpdateUserRequestDTO request = new UpdateUserRequestDTO("stevelacy", null, null);

        when(userRepository.findById(userUpdate.getId())).thenReturn(Optional.of(userUpdate));
        when(userRepository.findUserByUsername(request.username())).thenReturn(Optional.of(user));

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> userService.updateUserProfile(request, userUpdate.getId())
        );

        assertEquals("Username already exists!", exception.getMessage());

        verify(userRepository, times(1)).findById(userUpdate.getId());
        verify(userRepository, times(1)).findUserByUsername(request.username());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should user found successfully")
    void userFoundSuccessfully() {
        User user = new User();
        user.setUsername("allofthelights");

        when(userRepository.findUserByUsername(user.getUsername())).thenReturn(Optional.of(user));

        User userFound = userService.findUserByUsername(user.getUsername());

        assertNotNull(userFound);
        assertEquals("allofthelights", userFound.getUsername());
        verify(userRepository, times(1)).findUserByUsername(user.getUsername());
    }

    @Test
    @DisplayName("Should throw NotFoundException when user username not found")
    void shouldThrowNotFoundExceptionWhenUserNotFound() {
        String username = "opium";

        when(userRepository.findUserByUsername(username)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> userService.findUserByUsername(username)
        );

        assertEquals("User not found!", exception.getMessage());

        verify(userRepository, times(1)).findUserByUsername(username);
    }

    @Test
    @DisplayName("Should find user by email successfully")
    void shouldFindUserByEmailSuccessfully() {
        User user = new User();
        user.setEmail("ye@gmail.com");

        when(userRepository.findUserByEmail(user.getEmail())).thenReturn(Optional.of(user));

        User userFound = userService.findUserByEmail(user.getEmail());

        assertNotNull(userFound);
        assertEquals("ye@gmail.com", userFound.getEmail());
        verify(userRepository, times(1)).findUserByEmail(user.getEmail());
    }

    @Test
    @DisplayName("Should throw NotFoundException when user email not found")
    void shouldThrowNotFoundExceptionWhenUserEmailNotFound(){
        String userEmail = "macmiller@gmail.com";

        when(userRepository.findUserByEmail(userEmail)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> userService.findUserByEmail(userEmail)
        );

        assertEquals("User not found!", exception.getMessage());

        verify(userRepository, times(1)).findUserByEmail(userEmail);
    }

    @Test
    @DisplayName("Should find user by id successfully")
    void shouldFindUserByIdSuccessfully(){
        User user = new User();
        user.setUsername("ye");
        user.setId(UUID.randomUUID());

        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        User userFound = userService.findUserById(user.getId());

        assertNotNull(userFound);
        assertEquals(user.getId(), userFound.getId());
        assertEquals("ye", userFound.getUsername());
        verify(userRepository, times(1)).findById(user.getId());
    }

    @Test
    @DisplayName("Should throw NotFoundException when user id not found")
    void shouldThrowNotFoundExceptionWhenUserIdNotFound(){
        UUID userId= UUID.randomUUID();

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(
                NotFoundException.class,
                () -> userService.findUserById(userId)
        );

        assertEquals("User not found!", exception.getMessage());

        verify(userRepository, times(1)).findById(userId);
    }
}
