
package com.example.task_management_api.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Consolidated validation tests for password-related DTOs.
 */
class PasswordDTOValidationTest {

    private final Validator validator =
            Validation.buildDefaultValidatorFactory().getValidator();

    static Stream<Arguments> validPasswordDTOs() {
        return Stream.of(
                Arguments.of(
                        "ChangePasswordRequestDTO",
                        createChangePasswordDTO("OldPassword@123", "NewPassword@123")
                ),
                Arguments.of(
                        "UserRequestDTO",
                        createUserRequestDTO("Harsha", "harsha@example.com", "Password@123")
                )
        );
    }

    static Stream<Arguments> invalidPasswordDTOs() {
        return Stream.of(
                Arguments.of("ChangePasswordRequestDTO - missing fields", createChangePasswordDTO(null, null)),
                Arguments.of("ChangePasswordRequestDTO - short password", createChangePasswordDTO("OldPassword@123", "abc")),
                Arguments.of("UserRequestDTO - missing fields", createUserRequestDTO(null, null, null)),
                Arguments.of("UserRequestDTO - invalid email", createUserRequestDTO("Harsha", "invalid-email", "Password@123")),
                Arguments.of("UserRequestDTO - short password", createUserRequestDTO("Harsha", "harsha@example.com", "abc"))
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validPasswordDTOs")
    void shouldPassValidation(String description, Object dto) {
        assertTrue(validator.validate(dto).isEmpty(), description + " should be valid");
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidPasswordDTOs")
    void shouldFailValidation(String description, Object dto) {
        assertFalse(validator.validate(dto).isEmpty(), description + " should fail validation");
    }

    private static ChangePasswordRequestDTO createChangePasswordDTO(String current, String newPassword) {
        ChangePasswordRequestDTO dto = new ChangePasswordRequestDTO();
        dto.setCurrentPassword(current);
        dto.setNewPassword(newPassword);
        return dto;
    }

    private static UserRequestDTO createUserRequestDTO(String name, String email, String password) {
        UserRequestDTO dto = new UserRequestDTO();
        dto.setName(name);
        dto.setEmail(email);
        dto.setPassword(password);
        return dto;
    }
}
