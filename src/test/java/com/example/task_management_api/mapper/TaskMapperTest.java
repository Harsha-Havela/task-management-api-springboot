
package com.example.task_management_api.mapper;

import com.example.task_management_api.dto.TaskResponseDTO;
import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.model.TaskStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TaskMapperTest {

    private final TaskMapper taskMapper = new TaskMapper();

    @Test
    void shouldMapTaskToResponseDTO_whenTaskIsValid() {

        // Arrange
        LocalDate dueDate = LocalDate.of(2026, 12, 15);

        Task task = mock(Task.class);

        when(task.getId()).thenReturn(1);
        when(task.getTitle()).thenReturn("Complete API");
        when(task.getDescription()).thenReturn("Finish backend API");
        when(task.getStatus()).thenReturn(TaskStatus.PENDING);
        when(task.getUserId()).thenReturn(1);
        when(task.getPriority()).thenReturn(TaskPriority.MEDIUM);
        when(task.getDueDate()).thenReturn(dueDate);

        // Act
        TaskResponseDTO result = taskMapper.toResponseDTO(task);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals("Complete API", result.getTitle());
        assertEquals("Finish backend API", result.getDescription());
        assertEquals(TaskStatus.PENDING, result.getStatus());
        assertEquals(1, result.getUserId());
        assertEquals(TaskPriority.MEDIUM, result.getPriority());
        assertEquals(dueDate, result.getDueDate());
    }
}
