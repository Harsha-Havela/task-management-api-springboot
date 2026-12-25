package com.example.task_management_api.service;

import com.example.task_management_api.dto.TaskPageResponseDTO;
import com.example.task_management_api.dto.TaskResponseDTO;
import com.example.task_management_api.mapper.TaskMapper;
import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskStatus;
import com.example.task_management_api.repository.TaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TaskPaginationService {

    private final TaskRepository taskRepository;
    private final TaskMapper taskMapper;

    public TaskPaginationService(TaskRepository taskRepository, TaskMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    public TaskPageResponseDTO getPage(int requestedLimit, String after, TaskStatus status) {
        if (requestedLimit < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "limit must be positive");
        }

        Integer afterId = parseCursor(after);
        int limit = Math.min(requestedLimit, 100);
        List<Task> tasks = taskRepository.findPage(status, afterId, limit + 1);
        boolean hasNext = tasks.size() > limit;
        if (hasNext) {
            tasks = tasks.subList(0, limit);
        }

        List<TaskResponseDTO> items = tasks.stream()
                .map(taskMapper::toResponseDTO)
                .toList();
        String nextCursor = hasNext && !tasks.isEmpty()
                ? String.valueOf(tasks.get(tasks.size() - 1).getId())
                : null;
        return new TaskPageResponseDTO(items, nextCursor);
    }

    private Integer parseCursor(String after) {
        if (after == null || after.isBlank()) {
            return null;
        }
        try {
            int cursor = Integer.parseInt(after);
            if (cursor < 1) {
                throw new NumberFormatException();
            }
            return cursor;
        } catch (NumberFormatException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "after must be a positive task ID");
        }
    }
}
