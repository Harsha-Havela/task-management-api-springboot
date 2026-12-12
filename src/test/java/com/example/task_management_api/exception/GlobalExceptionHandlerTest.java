
package com.example.task_management_api.exception;

import com.example.task_management_api.model.TaskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleInvalidRequestBody_shouldReturnBadRequest() {

        HttpMessageNotReadableException exception =
                new HttpMessageNotReadableException(
                        "Invalid request",
                        new MockHttpInputMessage(
                                "{}".getBytes(StandardCharsets.UTF_8)
                        )
                );

        ResponseEntity<Map<String, String>> response =
                handler.handleInvalidRequestBody(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "Invalid request body or field value",
                response.getBody().get("error")
        );
    }

    @Test
    void handleInvalidRequestBody_shouldReturnTaskStatusError() throws Exception {

        InvalidFormatException invalidFormat =
                assertThrows(
                        InvalidFormatException.class,
                        () -> JsonMapper.builder()
                                .build()
                                .readValue("\"INVALID_STATUS\"", TaskStatus.class)
                );

        HttpMessageNotReadableException exception =
                new HttpMessageNotReadableException(
                        "Invalid task status",
                        invalidFormat,
                        new MockHttpInputMessage(
                                "\"INVALID_STATUS\"".getBytes(StandardCharsets.UTF_8)
                        )
                );

        ResponseEntity<Map<String, String>> response =
                handler.handleInvalidRequestBody(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "Invalid task status. Allowed values are: PENDING, IN_PROGRESS, COMPLETED",
                response.getBody().get("error")
        );
    }

    @Test
    void handleInvalidRequestBody_shouldReturnGenericErrorForOtherInvalidFormat()
            throws Exception {

        InvalidFormatException invalidFormat =
                assertThrows(
                        InvalidFormatException.class,
                        () -> JsonMapper.builder()
                                .build()
                                .readValue("\"not-a-number\"", Integer.class)
                );

        HttpMessageNotReadableException exception =
                new HttpMessageNotReadableException(
                        "Invalid number",
                        invalidFormat,
                        new MockHttpInputMessage(
                                "\"not-a-number\"".getBytes(StandardCharsets.UTF_8)
                        )
                );

        ResponseEntity<Map<String, String>> response =
                handler.handleInvalidRequestBody(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "Invalid request body or field value",
                response.getBody().get("error")
        );
    }

    @Test
    void handleStandardExceptions_shouldReturnCorrectStatus() {
        // Test IllegalArgument (Bad Request)
        ResponseEntity<Map<String, String>> badRequest =
                handler.handleIllegalArgument(
                        new IllegalArgumentException("Invalid input")
                );
        assertEquals(HttpStatus.BAD_REQUEST, badRequest.getStatusCode());
        assertEquals("Invalid input", badRequest.getBody().get("error"));

        // Test ResourceNotFound (Not Found)
        ResponseEntity<Map<String, String>> notFound =
                handler.handleResourceNotFound(
                        new ResourceNotFoundException("User not found")
                );
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
        assertEquals("User not found", notFound.getBody().get("error"));

        // Test DuplicateResource (Conflict)
        ResponseEntity<Map<String, String>> conflict =
                handler.handleDuplicateResource(
                        new DuplicateResourceException("Email already exists")
                );
        assertEquals(HttpStatus.CONFLICT, conflict.getStatusCode());
        assertEquals("Email already exists", conflict.getBody().get("error"));

        // Test IllegalState (Conflict)
        ResponseEntity<Map<String, String>> conflict2 =
                handler.handleIllegalState(
                        new IllegalStateException("Cannot delete user")
                );
        assertEquals(HttpStatus.CONFLICT, conflict2.getStatusCode());
        assertEquals("Cannot delete user", conflict2.getBody().get("error"));

        // Test General Exception (Internal Server Error)
        ResponseEntity<Map<String, String>> serverError =
                handler.handleGeneralException(
                        new RuntimeException("Unexpected error")
                );
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, serverError.getStatusCode());
        assertEquals("An unexpected error occurred", serverError.getBody().get("error"));
    }
}
