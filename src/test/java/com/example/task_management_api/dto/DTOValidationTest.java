
package com.example.task_management_api.dto;

import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.model.TaskStatus;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Consolidated validation tests for Task and User update DTOs.
 */
class DTOValidationTest {

    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void shouldCreateTaskRequestDTOWithValidData() {
        TaskRequestDTO dto = new TaskRequestDTO();
        LocalDate dueDate = LocalDate.now().plusDays(5);

        dto.setTitle("Complete assignment");
        dto.setDescription("Complete Spring Boot assignment");
        dto.setStatus(TaskStatus.PENDING);
        dto.setUserId(1);
        dto.setPriority(TaskPriority.HIGH);
        dto.setDueDate(dueDate);

        assertEquals("Complete assignment", dto.getTitle());
        assertEquals("Complete Spring Boot assignment", dto.getDescription());
        assertEquals(TaskStatus.PENDING, dto.getStatus());
        assertEquals(1, dto.getUserId());
        assertEquals(TaskPriority.HIGH, dto.getPriority());
        assertEquals(dueDate, dto.getDueDate());

        assertTrue(validator.validate(dto).isEmpty());
    }

    @ParameterizedTest
    @MethodSource("invalidDTOs")
    void shouldFailValidation(String description, Object dto) {
        assertFalse(validator.validate(dto).isEmpty(), description + " should fail validation");
    }

    static Stream<Arguments> invalidDTOs() {
        TaskRequestDTO emptyTaskDTO = new TaskRequestDTO();

        TaskRequestDTO invalidTaskDTO = new TaskRequestDTO();
        invalidTaskDTO.setTitle("");
        invalidTaskDTO.setUserId(0);

        UserUpdateRequestDTO emptyUpdateDTO = new UserUpdateRequestDTO();

        UserUpdateRequestDTO invalidUpdateDTO = new UserUpdateRequestDTO();
        invalidUpdateDTO.setName("Harsha");
        invalidUpdateDTO.setEmail("invalid-email");

        return Stream.of(
                Arguments.of("TaskRequestDTO - missing required fields", emptyTaskDTO),
                Arguments.of("TaskRequestDTO - invalid fields", invalidTaskDTO),
                Arguments.of("UserUpdateRequestDTO - missing required fields", emptyUpdateDTO),
                Arguments.of("UserUpdateRequestDTO - invalid email", invalidUpdateDTO)
        );
    }

    @Test
    void shouldCreateUserUpdateDTOWithValidData() {
        UserUpdateRequestDTO dto = new UserUpdateRequestDTO();

        dto.setName("Harsha Updated");
        dto.setEmail("updated@example.com");

        assertEquals("Harsha Updated", dto.getName());
        assertEquals("updated@example.com", dto.getEmail());

        assertTrue(validator.validate(dto).isEmpty());
    }
}
