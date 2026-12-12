package com.example.task_management_api.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CustomExceptionsTest {

    @Test
    void duplicateResourceException_shouldPreserveMessage() {

        DuplicateResourceException exception =
                new DuplicateResourceException("Email already exists");

        assertEquals("Email already exists", exception.getMessage());
    }

    @Test
    void resourceNotFoundException_shouldPreserveMessage() {

        ResourceNotFoundException exception =
                new ResourceNotFoundException("User not found");

        assertEquals("User not found", exception.getMessage());
    }
}