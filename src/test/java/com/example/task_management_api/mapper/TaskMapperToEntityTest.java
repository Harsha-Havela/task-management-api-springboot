package com.example.task_management_api.mapper;

import com.example.task_management_api.dto.TaskRequestDTO;
import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.model.TaskStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TaskMapperToEntityTest {

    private final TaskMapper taskMapper = new TaskMapper();

    @Test
    void toEntity_shouldConvertDTOToEntity() {
        // Arrange
        TaskRequestDTO dto = new TaskRequestDTO();
        dto.setTitle("Test Task");
        dto.setDescription("Test Description");
        dto.setStatus(TaskStatus.PENDING);
        dto.setPriority(TaskPriority.HIGH);
        dto.setDueDate(LocalDate.of(2026, 12, 20));
        dto.setUserId(1);

        // Act
        Task result = taskMapper.toEntity(dto);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.getId()); // ID should be 0 for new entities
        assertEquals("Test Task", result.getTitle());
        assertEquals("Test Description", result.getDescription());
        assertNull(result.getUser()); // User should be null initially
        assertEquals(TaskStatus.PENDING, result.getStatus());
        assertEquals(TaskPriority.HIGH, result.getPriority());
        assertEquals(LocalDate.of(2026, 12, 20), result.getDueDate());
    }

    @Test
    void toEntity_shouldHandleNullDescription() {
        // Arrange
        TaskRequestDTO dto = new TaskRequestDTO();
        dto.setTitle("Task without description");
        dto.setDescription(null);
        dto.setStatus(TaskStatus.IN_PROGRESS);
        dto.setPriority(TaskPriority.MEDIUM);
        dto.setDueDate(LocalDate.of(2026, 12, 25));
        dto.setUserId(2);

        // Act
        Task result = taskMapper.toEntity(dto);

        // Assert
        assertNotNull(result);
        assertEquals("Task without description", result.getTitle());
        assertNull(result.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, result.getStatus());
        assertEquals(TaskPriority.MEDIUM, result.getPriority());
    }

    @Test
void toEntity_shouldThrowExceptionWhenDTOIsNull() {

    IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> taskMapper.toEntity(null)
    );

    assertEquals("TaskRequestDTO cannot be null", exception.getMessage());
}
}
