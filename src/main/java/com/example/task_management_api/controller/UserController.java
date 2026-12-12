
package com.example.task_management_api.controller;

import com.example.task_management_api.dto.ChangePasswordRequestDTO;
import com.example.task_management_api.dto.UserRequestDTO;
import com.example.task_management_api.dto.UserResponseDTO;
import com.example.task_management_api.dto.UserUpdateRequestDTO;
import com.example.task_management_api.mapper.UserMapper;
import com.example.task_management_api.model.User;
import com.example.task_management_api.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final UserMapper userMapper;

    // Constructor injection for UserService and UserMapper
    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }

    // Creates a user and returns safe user information
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO createUser(
            @Valid @RequestBody UserRequestDTO request) {

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPasswordHash(request.getPassword());

        User savedUser = userService.createUser(user);

        return userMapper.toResponseDTO(savedUser);
    }

    // Retrieves all users
    @GetMapping
    public List<UserResponseDTO> getAllUsers() {

        return userService.getAllUsers()
                .stream()
                .map(userMapper::toResponseDTO)
                .toList();
    }

    // Retrieves a specific user
    @GetMapping("/{id}")
    public UserResponseDTO getUserById(@PathVariable int id) {

        User user = userService.getUserById(id);

        return userMapper.toResponseDTO(user);
    }

    // Updates an existing user
    @PutMapping("/{id}")
    public UserResponseDTO updateUser(
            @PathVariable int id,
            @Valid @RequestBody UserUpdateRequestDTO request) {

        User user = new User();

        user.setId(id);
        user.setName(request.getName());
        user.setEmail(request.getEmail());

        User updatedUser = userService.updateUser(user);

        return userMapper.toResponseDTO(updatedUser);
    }

    // Changes a user's password
    @PatchMapping("/{id}/change-password")
    public ResponseEntity<Map<String, String>> changePassword(
            @PathVariable int id,
            @Valid @RequestBody ChangePasswordRequestDTO request) {

        userService.changePassword(id, request);

        return ResponseEntity.ok(
                Map.of("message", "Password updated successfully")
        );
    }

    // Deletes a user only if they have no assigned tasks
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteUser(
            @PathVariable int id) {

        userService.deleteUser(id);

        return ResponseEntity.ok(
                Map.of("message", "User with ID " + id + " deleted successfully")
        );
    }
}
