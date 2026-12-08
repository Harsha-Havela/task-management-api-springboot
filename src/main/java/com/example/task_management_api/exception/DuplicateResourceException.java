package com.example.task_management_api.exception;

// Represents an attempt to create a resource that already exists
public class DuplicateResourceException extends RuntimeException {

    // Creates an exception with a custom error message
    public DuplicateResourceException(String message) {
        super(message);
    }
}