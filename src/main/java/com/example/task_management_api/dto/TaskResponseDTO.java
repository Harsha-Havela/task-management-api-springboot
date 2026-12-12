
package com.example.task_management_api.dto;

import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.model.TaskStatus;

import java.time.LocalDate;

// Contains task details returned by the API
public class TaskResponseDTO {

    private int id;
    private String title;
    private String description;
    private TaskStatus status;
    private int userId;
    private TaskPriority priority;
    private LocalDate dueDate;

    public TaskResponseDTO(int id, String title, String description,
                           TaskStatus status, int userId,
                           TaskPriority priority, LocalDate dueDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.userId = userId;
        this.priority = priority;
        this.dueDate = dueDate;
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

    public TaskPriority getPriority() {
        return priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }
}
