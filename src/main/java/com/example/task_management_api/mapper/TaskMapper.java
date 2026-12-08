
package com.example.task_management_api.mapper;

import com.example.task_management_api.dto.TaskResponseDTO;
import com.example.task_management_api.model.Task;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    // Converts Task model into TaskResponseDTO
    public TaskResponseDTO toResponseDTO(Task task) {
        return new TaskResponseDTO(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getUserId()
        );
    }
}
