
package com.example.task_management_api.mapper;

import com.example.task_management_api.dto.UserResponseDTO;
import com.example.task_management_api.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    private final UserMapper userMapper = new UserMapper();

    @Test
    void shouldMapUserToResponseDTO_whenUserIsValid() {

        // Arrange
        User user = new User(
                1,
                "Harsha",
                "harsha@example.com",
                "hashedPassword"
        );

        // Act
        UserResponseDTO result = userMapper.toResponseDTO(user);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Harsha", result.getName());
        assertEquals("harsha@example.com", result.getEmail());
    }

    @Test
    void shouldNotExposePasswordHash_whenMappingUser() {

        // Arrange
        User user = new User(
                1,
                "Harsha",
                "harsha@example.com",
                "secretHash"
        );

        // Act
        UserResponseDTO result = userMapper.toResponseDTO(user);

        // Assert
        assertNotNull(result);
        assertFalse(result.toString().contains("secretHash"));
    }
}
