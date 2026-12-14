package com.example.task_management_api.controller;

import com.example.task_management_api.dto.ChangePasswordRequestDTO;
import com.example.task_management_api.dto.UserResponseDTO;
import com.example.task_management_api.mapper.UserMapper;
import com.example.task_management_api.model.User;
import com.example.task_management_api.service.UserService;
import com.example.task_management_api.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private UserMapper userMapper;

    @Test
    void createUser_shouldReturnCreatedUser() throws Exception {

        User inputUser = new User();
        inputUser.setName("Harsha");
        inputUser.setEmail("harsha@example.com");
        inputUser.setPasswordHash("Harsha@123");

        User savedUser = new User(1, "Harsha", "harsha@example.com", "hash");
        UserResponseDTO response =
                new UserResponseDTO(1, "Harsha", "harsha@example.com");

        when(userMapper.toEntity(any())).thenReturn(inputUser);
        when(userService.createUser(any(User.class))).thenReturn(savedUser);
        when(userMapper.toResponseDTO(savedUser)).thenReturn(response);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Harsha",
                                  "email": "harsha@example.com",
                                  "password": "Harsha@123"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Harsha"))
                .andExpect(jsonPath("$.email").value("harsha@example.com"));
    }

    @Test
    void createUser_shouldReturnBadRequestForInvalidInput() throws Exception {

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "invalid-email",
                                  "password": "weak"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAllUsersOrGetById_shouldReturnUsersCorrectly() throws Exception {

        User user = new User(1, "Harsha", "harsha@example.com", "hash");

        when(userService.getAllUsers()).thenReturn(List.of(user));
        when(userService.getUserById(1)).thenReturn(user);
        when(userMapper.toResponseDTO(user))
                .thenReturn(new UserResponseDTO(
                        1, "Harsha", "harsha@example.com"
                ));

        // Test getAllUsers
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Harsha"));

        // Test getUserById
        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void getAllUsersOrGetById_shouldHandleEmptyOrNotFound() throws Exception {

        when(userService.getAllUsers()).thenReturn(List.of());
        when(userService.getUserById(99))
                .thenThrow(new com.example.task_management_api.exception.ResourceNotFoundException(
                        "User not found"
                ));

        // Test empty list
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));

        // Test not found
        mockMvc.perform(get("/api/users/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("User not found"));
    }

    @Test
    void updateUser_shouldReturnUpdatedUser() throws Exception {

        User existingUser = new User(1, "Old", "old@example.com", "hash");
        User updatedUser = new User(1, "Updated", "updated@example.com", "hash");
        UserResponseDTO response = new UserResponseDTO(
                1, "Updated", "updated@example.com"
        );

        when(userService.getUserById(1)).thenReturn(existingUser);
        when(userMapper.updateEntity(any(User.class), any())).thenReturn(updatedUser);
        when(userService.updateUser(any(User.class))).thenReturn(updatedUser);
        when(userMapper.toResponseDTO(updatedUser)).thenReturn(response);

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Updated",
                                  "email": "updated@example.com"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"));
    }

    @Test
    void updateUser_shouldReturnBadRequestForInvalidInput() throws Exception {

        mockMvc.perform(put("/api/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "email": "wrong"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void changePassword_shouldReturnSuccessMessage() throws Exception {

        doNothing().when(userService)
                .changePassword(eq(1), any(ChangePasswordRequestDTO.class));

        mockMvc.perform(patch("/api/users/1/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "currentPassword": "OldPass@123",
                                  "newPassword": "NewPass@123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Password updated successfully"));
    }

    @Test
    void changePassword_shouldReturnBadRequestForInvalidPassword() throws Exception {

        mockMvc.perform(patch("/api/users/1/change-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "currentPassword": "",
                                  "newPassword": "weak"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteUser_shouldReturnNoContent() throws Exception {

        when(userService.deleteUser(1)).thenReturn(true);

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteUser_shouldReturnConflictWhenTasksExist() throws Exception {

        when(userService.deleteUser(1))
                .thenThrow(new IllegalStateException(
                        "Cannot delete user because tasks are assigned to them"
                ));

        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value("Cannot delete user because tasks are assigned to them"));
    }
}