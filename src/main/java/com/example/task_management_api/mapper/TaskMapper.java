package com.example.task_management_api.mapper;

import com.example.task_management_api.dto.TaskRequestDTO;
import com.example.task_management_api.dto.TaskResponseDTO;
import com.example.task_management_api.model.Task;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    // Converts TaskRequestDTO into Task entity
    public Task toEntity(TaskRequestDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("TaskRequestDTO cannot be null");
        }
        return new Task(
                0,
                dto.getTitle(),
                dto.getDescription(),
                null,
                dto.getStatus(),
                dto.getPriority(),
                dto.getDueDate()
        );
    }

    // Converts Task model into TaskResponseDTO
    public TaskResponseDTO toResponseDTO(Task task) {
        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getUserId(),
                task.getPriority(),
                task.getDueDate()
        );
    }
}