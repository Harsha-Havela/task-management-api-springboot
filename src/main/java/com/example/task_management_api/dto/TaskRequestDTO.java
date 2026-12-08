
package com.example.task_management_api.dto;

import com.example.task_management_api.model.TaskStatus;
import jakarta.validation.constraints.*;

// Contains the task details accepted by the API
public class TaskRequestDTO {

    @NotBlank(message = "Task title is required")
    @Size(max = 150, message = "Task title cannot exceed 150 characters")
    private String title;

    @Size(max = 500, message = "Description cannot exceed 500 characters")
    private String description;

    // Ensures that the task has one of the supported statuses
    @NotNull(message = "Task status is required")
    private TaskStatus status;

    @Min(value = 1, message = "User ID must be greater than 0")
    private int userId;

    public TaskRequestDTO(String title, String description, TaskStatus status, int userId) {
        this.title = title;
        this.description = description;
        this.status = status;
        this.userId = userId;
    }

    // Creates an empty TaskRequestDTO object (For Jackson)
    public TaskRequestDTO() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}
