package com.example.task_management_api.exception;

// Represents a resource that could not be found
public class ResourceNotFoundException extends RuntimeException {

    // Creates an exception with a custom error message
    public ResourceNotFoundException(String message) {
        super(message);
    }
}