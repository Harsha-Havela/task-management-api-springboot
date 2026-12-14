package com.example.task_management_api.mapper;

import com.example.task_management_api.dto.UserRequestDTO;
import com.example.task_management_api.dto.UserResponseDTO;
import com.example.task_management_api.dto.UserUpdateRequestDTO;
import com.example.task_management_api.model.User;
import org.springframework.stereotype.Component;

/**
 * Handles conversion between User entities and DTOs.
 * Responsible for mapping logic only - password hashing remains in UserService.
 */
@Component
public class UserMapper {

    /**
     * Converts UserRequestDTO to User entity for creation.
     * Note: Password is NOT hashed here - that's UserService's responsibility.
     */
    public User toEntity(UserRequestDTO dto) {
        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPasswordHash(dto.getPassword()); // Service will hash this
        return user;
    }

    /**
     * Updates an existing User entity from UserUpdateRequestDTO.
     * Preserves ID and password hash from the existing user.
     */
    public User updateEntity(User existingUser, UserUpdateRequestDTO dto) {
        existingUser.setName(dto.getName());
        existingUser.setEmail(dto.getEmail());
        // ID and passwordHash are preserved from existingUser
        return existingUser;
    }

    /**
     * Converts User entity to UserResponseDTO.
     * Never exposes password hash.
     */
    public UserResponseDTO toResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }
}
