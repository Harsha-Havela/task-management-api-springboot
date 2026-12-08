package com.example.task_management_api.mapper;

import com.example.task_management_api.dto.UserResponseDTO;
import com.example.task_management_api.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    // Converts User model into UserResponseDTO
    public UserResponseDTO toResponseDTO(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }
}
