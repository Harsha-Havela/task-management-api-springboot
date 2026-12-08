
package com.example.task_management_api.controller;

import com.example.task_management_api.dto.TaskRequestDTO;
import com.example.task_management_api.dto.TaskResponseDTO;
import com.example.task_management_api.mapper.TaskMapper;
import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskStatus;
import com.example.task_management_api.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// Handles HTTP requests related to tasks
@RestController
@RequestMapping("/api")
public class TaskController {


    private final TaskService taskService;
    private final TaskMapper taskMapper;

    // Constructor injection for TaskService and TaskMapper
    public TaskController(TaskService taskService, TaskMapper taskMapper) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;
    }

    // Creates a new task and returns its details
    @PostMapping("/tasks")
    public TaskResponseDTO createTask(@Valid @RequestBody TaskRequestDTO request) {

        Task task = new Task(
                0,
                request.getTitle(),
                request.getDescription(),
                request.getStatus(),
                request.getUserId()
        );

        Task createdTask = taskService.createTask(task);

        return taskMapper.toResponseDTO(createdTask);
    }

    // Retrieves all tasks grouped by user ID
    @GetMapping("/tasks")
    public Map<Long, Map<Long, Task>> getAllTasks() {
        return taskService.getAllTasks();
    }

    // Retrieves a specific task using userId and taskId
    @GetMapping("/users/{userId}/tasks/{taskId}")
    public TaskResponseDTO getTaskById(
            @PathVariable int userId,
            @PathVariable int taskId) {

        Task task = taskService.getTaskById(userId, taskId);

        return taskMapper.toResponseDTO(task);
    }

    // Retrieves tasks by status
    @GetMapping("/tasks/status/{status}")
    public List<TaskResponseDTO> getTasksByStatus(@PathVariable TaskStatus status) {

        return taskService.getTasksByStatus(status)
                .stream()
                .map(taskMapper::toResponseDTO)
                .toList();
    }

    // Retrieves tasks assigned to a user
    @GetMapping("/tasks/user/{userId}")
    public List<TaskResponseDTO> getTasksByUserId(@PathVariable int userId) {

        return taskService.getTasksByUserId(userId)
                .stream()
                .map(taskMapper::toResponseDTO)
                .toList();
    }

    // Updates an existing task and returns its response details
    @PutMapping("/users/{userId}/tasks/{taskId}")
    public TaskResponseDTO updateTask(
            @PathVariable int userId,
            @PathVariable int taskId,
            @Valid @RequestBody TaskRequestDTO request) {

        Task task = new Task(
                taskId,
                request.getTitle(),
                request.getDescription(),
                request.getStatus(),
                request.getUserId()
        );

        Task updatedTask = taskService.updateTask(userId, task);

        return taskMapper.toResponseDTO(updatedTask);
    }

    // Deletes a task using userId and taskId
    @DeleteMapping("/users/{userId}/tasks/{taskId}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable int userId,
            @PathVariable int taskId) {

        taskService.deleteTask(userId, taskId);

        return ResponseEntity.noContent().build();
    }
}
