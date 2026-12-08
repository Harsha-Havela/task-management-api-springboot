
package com.example.task_management_api.dto;

import com.example.task_management_api.model.TaskStatus;

// Contains task details returned by the API
public class TaskResponseDTO {

    private int id;
    private String title;
    private String description;
    private TaskStatus status;
    private int userId;

    public TaskResponseDTO(int id, String title, String description, TaskStatus status, int userId) {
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

    public TaskStatus getStatus() {
        return status;
    }

    public int getUserId() {
        return userId;
    }
}
