package com.example.task_management_api.dto;

// Contains only safe user details returned by the API
public class UserResponseDTO {

    private int id;
    private String name;
    private String email;

    public UserResponseDTO(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}