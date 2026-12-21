package com.example.demo.service;

import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void getUserById_ExistingId_ReturnsUser() {
        // Arrange
        User mockUser = new User(1L, "Grace", "grace@example.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(mockUser));

        // Act
        User result = userService.getUserById(1L);

        // Assert
        assertThat(result.getName()).isEqualTo("Grace");
        verify(userRepository, times(1)).findById(1L);
    }

    @Test
    void getUserById_MissingId_ThrowsException() {
        // Arrange
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RuntimeException.class, () -> userService.getUserById(99L));
    }

    @Test
    void createUser_ValidUser_SavesAndReturnsUser() {
        // Arrange
        User newUser = new User(null, "Grace", "grace@example.com");
        User savedUser = new User(1L, "Grace", "grace@example.com");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        User result = userService.createUser(newUser);

        // Assert
        assertThat(result.getId()).isEqualTo(1L);
        verify(userRepository).save(newUser);
    }
}
