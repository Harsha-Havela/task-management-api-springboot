
package com.example.task_management_api.service;

import com.example.task_management_api.dto.ChangePasswordRequestDTO;
import com.example.task_management_api.exception.DuplicateResourceException;
import com.example.task_management_api.exception.ResourceNotFoundException;
import com.example.task_management_api.model.User;
import com.example.task_management_api.repository.TaskRepository;
import com.example.task_management_api.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(
                1,
                "Harsha",
                "harsha@example.com",
                "password123"
        );
    }

    @Test
    void shouldCreateUserWithEncodedPassword_whenEmailIsNew() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(null);
        when(passwordEncoder.encode("password123"))
                .thenReturn("hashedPassword");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = userService.createUser(user);

        assertNotNull(result);
        assertEquals("hashedPassword", result.getPasswordHash());

        verify(passwordEncoder).encode("password123");
        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowDuplicateResourceException_whenCreatingUserWithExistingEmail() {
        when(userRepository.findByEmail(user.getEmail())).thenReturn(user);

        assertThrows(
                DuplicateResourceException.class,
                () -> userService.createUser(user)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldReturnAllUsers_whenUsersExist() {
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<User> result = userService.getAllUsers();

        assertEquals(1, result.size());
        assertEquals("Harsha", result.get(0).getName());
    }

    @Test
    void shouldReturnUser_whenUserIdExists() {
        when(userRepository.findById(1)).thenReturn(user);

        User result = userService.getUserById(1);

        assertEquals(1, result.getId());
        assertEquals("Harsha", result.getName());
    }

    @Test
    void shouldThrowResourceNotFoundException_whenUserIdDoesNotExist() {
        when(userRepository.findById(99)).thenReturn(null);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getUserById(99)
        );

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void shouldUpdateUser_whenEmailIsAvailableOrSame() {
        User updatedUser = new User(
                1,
                "Updated Name",
                "updated@example.com",
                null
        );
        
        User sameEmailUser = new User(
                1,
                "Updated Name",
                "harsha@example.com",
                null
        );

        when(userRepository.findById(1)).thenReturn(user);
        when(userRepository.findByEmail("updated@example.com")).thenReturn(null);
        when(userRepository.findByEmail("harsha@example.com")).thenReturn(user);
        when(userRepository.update(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Test with new email
        User result1 = userService.updateUser(updatedUser);
        assertEquals("Updated Name", result1.getName());
        assertEquals("updated@example.com", result1.getEmail());

        // Test with same email
        User result2 = userService.updateUser(sameEmailUser);
        assertEquals("Updated Name", result2.getName());
        assertEquals("harsha@example.com", result2.getEmail());

        verify(userRepository, times(2)).update(any(User.class));
    }

    @Test
    void shouldChangePassword_whenCurrentPasswordIsCorrect() {
        ChangePasswordRequestDTO request = new ChangePasswordRequestDTO();
        request.setCurrentPassword("password123");
        request.setNewPassword("newPassword123");

        when(userRepository.findById(1)).thenReturn(user);
        when(passwordEncoder.matches("password123", "password123"))
                .thenReturn(true);
        when(passwordEncoder.encode("newPassword123"))
                .thenReturn("newHashedPassword");

        userService.changePassword(1, request);

        verify(passwordEncoder).matches("password123", "password123");
        verify(passwordEncoder).encode("newPassword123");
        verify(userRepository).updatePasswordHash(1, "newHashedPassword");
    }

    @Test
    void shouldThrowExceptionForInvalidUpdateOrPasswordChange() {
        User anotherUser = new User(
                2,
                "Other User",
                "other@example.com",
                "hash"
        );

        User updatedUserWithDuplicateEmail = new User(
                1,
                "Harsha",
                "other@example.com",
                null
        );
        
        User missingUser = new User(
                99,
                "Updated",
                "updated@example.com",
                null
        );

        ChangePasswordRequestDTO wrongPasswordRequest = new ChangePasswordRequestDTO();
        wrongPasswordRequest.setCurrentPassword("wrongPassword");
        wrongPasswordRequest.setNewPassword("newPassword123");
        
        ChangePasswordRequestDTO validPasswordRequest = new ChangePasswordRequestDTO();
        validPasswordRequest.setCurrentPassword("password123");
        validPasswordRequest.setNewPassword("newPassword123");

        when(userRepository.findById(1)).thenReturn(user);
        when(userRepository.findById(99)).thenReturn(null);
        when(userRepository.findByEmail("other@example.com")).thenReturn(anotherUser);
        when(passwordEncoder.matches("wrongPassword", "password123")).thenReturn(false);

        // Test duplicate email on update
        assertThrows(
                DuplicateResourceException.class,
                () -> userService.updateUser(updatedUserWithDuplicateEmail)
        );
        
        // Test missing user on update
        ResourceNotFoundException updateException = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.updateUser(missingUser)
        );
        assertEquals("User not found", updateException.getMessage());

        // Test wrong current password
        IllegalArgumentException passwordException = assertThrows(
                IllegalArgumentException.class,
                () -> userService.changePassword(1, wrongPasswordRequest)
        );
        assertEquals("Current password is incorrect", passwordException.getMessage());
        
        // Test password change for missing user
        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.changePassword(99, validPasswordRequest)
        );

        verify(userRepository, never()).update(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
        verify(userRepository, never()).updatePasswordHash(anyInt(), anyString());
    }

    @Test
    void shouldDeleteUserOrThrowException_basedOnConditions() {
        when(userRepository.findById(1)).thenReturn(user);
        when(userRepository.findById(99)).thenReturn(null);
        when(taskRepository.existsByUserId(1)).thenReturn(false).thenReturn(true);
        when(userRepository.deleteById(1)).thenReturn(true);

        // Test successful deletion when user has no tasks
        boolean result = userService.deleteUser(1);
        assertTrue(result);
        verify(userRepository).deleteById(1);

        // Test rejection when user has tasks
        IllegalStateException taskException = assertThrows(
                IllegalStateException.class,
                () -> userService.deleteUser(1)
        );
        assertEquals(
                "Cannot delete user because tasks are assigned to them",
                taskException.getMessage()
        );

        // Test missing user
        ResourceNotFoundException notFoundException = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.deleteUser(99)
        );
        assertEquals("User not found", notFoundException.getMessage());
    }
}
