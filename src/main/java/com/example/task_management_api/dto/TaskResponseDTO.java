package com.example.task_management_api.dto;

// Contains task details returned by the API
public class TaskResponseDTO {

    private int id;
    private String title;
    private String description;
    private String status;
    private int userId;

    public TaskResponseDTO(int id, String title, String description, String status, int userId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.userId = userId;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getStatus() {
        return status;
    }

    public int getUserId() {
        return userId;
    }
}