
package com.example.task_management_api.mapper;

import com.example.task_management_api.dto.UserRequestDTO;
import com.example.task_management_api.dto.UserResponseDTO;
import com.example.task_management_api.dto.UserUpdateRequestDTO;
import com.example.task_management_api.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    private final UserMapper userMapper = new UserMapper();

    @Test
    void shouldMapRequestDTOToEntity_whenCreatingUser() {
        // Arrange
        UserRequestDTO dto = new UserRequestDTO();
        dto.setName("Harsha");
        dto.setEmail("harsha@example.com");
        dto.setPassword("rawPassword123");

        // Act
        User result = userMapper.toEntity(dto);

        // Assert
        assertNotNull(result);
        assertEquals("Harsha", result.getName());
        assertEquals("harsha@example.com", result.getEmail());
        assertEquals("rawPassword123", result.getPasswordHash());
        // Note: Mapper does NOT hash password - that's service responsibility
    }

    @Test
    void shouldUpdateExistingEntity_preservingIdAndPassword() {
        // Arrange
        User existingUser = new User(
                1,
                "OldName",
                "old@example.com",
                "hashedPassword123"
        );

        UserUpdateRequestDTO dto = new UserUpdateRequestDTO();
        dto.setName("NewName");
        dto.setEmail("new@example.com");

        // Act
        User result = userMapper.updateEntity(existingUser, dto);

        // Assert
        assertNotNull(result);
        assertSame(existingUser, result); // Should update same instance
        assertEquals(1, result.getId()); // ID preserved
        assertEquals("NewName", result.getName()); // Name updated
        assertEquals("new@example.com", result.getEmail()); // Email updated
        assertEquals("hashedPassword123", result.getPasswordHash()); // Password preserved
    }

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
