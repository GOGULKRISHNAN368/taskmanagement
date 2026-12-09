package com.example.taskmanagement.user.service;

import com.example.taskmanagement.user.dto.request.CreateUserRequest;
import com.example.taskmanagement.user.dto.request.UpdateUserRequest;
import com.example.taskmanagement.user.dto.response.UserResponse;
import com.example.taskmanagement.user.exception.UserAlreadyExistsException;
import com.example.taskmanagement.user.exception.UserNotFoundException;
import com.example.taskmanagement.user.mapper.UserMapper;
import com.example.taskmanagement.user.model.User;
import com.example.taskmanagement.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(userRepository, new UserMapper(), passwordEncoder);
    }

    @Test
    void createUserEncodesPasswordAndReturnsSafeResponse() {
        CreateUserRequest request = new CreateUserRequest(
                "Alex Morgan",
                "alex@example.com",
                "StrongPass123"
        );
        when(userRepository.existsByEmail("alex@example.com")).thenReturn(false);
        when(passwordEncoder.encode("StrongPass123")).thenReturn("$2a$10$encodedHash");
        when(userRepository.saveAndFlush(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.createUser(request);

        assertThat(response.name()).isEqualTo("Alex Morgan");
        assertThat(response.email()).isEqualTo("alex@example.com");
        verify(passwordEncoder).encode("StrongPass123");
        verify(userRepository).saveAndFlush(any(User.class));
    }

    @Test
    void createUserRejectsDuplicateEmail() {
        CreateUserRequest request = new CreateUserRequest(
                "Alex Morgan",
                "alex@example.com",
                "StrongPass123"
        );
        when(userRepository.existsByEmail("alex@example.com")).thenReturn(true);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessageContaining("alex@example.com");

        verify(userRepository, never()).saveAndFlush(any(User.class));
    }

    @Test
    void updateUserRejectsEmailOwnedByAnotherUser() {
        User existingUser = new User();
        existingUser.setName("Alex Morgan");
        existingUser.setEmail("alex@example.com");

        when(userRepository.findById(5L)).thenReturn(Optional.of(existingUser));
        when(userRepository.existsByEmailAndIdNot("taken@example.com", 5L)).thenReturn(true);

        assertThatThrownBy(() -> userService.updateUser(
                5L,
                new UpdateUserRequest("Alex Morgan", "taken@example.com")
        ))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessageContaining("taken@example.com");
    }

    @Test
    void getUserByIdThrowsWhenMissing() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(99L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("99");
    }
}
