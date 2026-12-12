package com.example.task_management_api.controller;

import com.example.task_management_api.dto.TaskRequestDTO;
import com.example.task_management_api.dto.TaskResponseDTO;
import com.example.task_management_api.mapper.TaskMapper;
import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskStatus;
import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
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
    public ResponseEntity<TaskResponseDTO> createTask(
            @Valid @RequestBody TaskRequestDTO request) {

        Task task = taskMapper.toEntity(request);
        Task createdTask = taskService.createTask(task, request.getUserId());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(taskMapper.toResponseDTO(createdTask));
    }

    // Retrieves all tasks grouped by user ID
    @GetMapping("/tasks")
    public Map<Long, Map<Long, TaskResponseDTO>> getAllTasks() {

        Map<Long, Map<Long, TaskResponseDTO>> response = new HashMap<>();

        Map<Long, Map<Long, Task>> tasks = taskService.getAllTasks();

        for (Map.Entry<Long, Map<Long, Task>> userEntry : tasks.entrySet()) {

            Map<Long, TaskResponseDTO> userTasks = new HashMap<>();

            for (Map.Entry<Long, Task> taskEntry : userEntry.getValue().entrySet()) {
                userTasks.put(
                        taskEntry.getKey(),
                        taskMapper.toResponseDTO(taskEntry.getValue())
                );
            }

            response.put(userEntry.getKey(), userTasks);
        }

        return response;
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
    public List<TaskResponseDTO> getTasksByStatus(
            @PathVariable TaskStatus status) {

        return convertToResponseDTOs(taskService.getTasksByStatus(status));
    }

    // Retrieves tasks by priority
    @GetMapping("/tasks/priority/{priority}")
    public List<TaskResponseDTO> getTasksByPriority(
            @PathVariable TaskPriority priority) {

        return convertToResponseDTOs(taskService.getTasksByPriority(priority));
    }

    // Retrieves tasks assigned to a user
    @GetMapping("/tasks/user/{userId}")
    public List<TaskResponseDTO> getTasksByUserId(
            @PathVariable int userId) {

        return convertToResponseDTOs(taskService.getTasksByUserId(userId));
    }

    // Retrieves tasks by user ID and status
    @GetMapping("/tasks/user/{userId}/status/{status}")
    public List<TaskResponseDTO> getTasksByUserIdAndStatus(
            @PathVariable int userId,
            @PathVariable TaskStatus status) {

        return convertToResponseDTOs(
                taskService.getTasksByUserIdAndStatus(userId, status)
        );
    }

    // Retrieves tasks by user ID and priority
    @GetMapping("/tasks/user/{userId}/priority/{priority}")
    public List<TaskResponseDTO> getTasksByUserIdAndPriority(
            @PathVariable int userId,
            @PathVariable TaskPriority priority) {

        return convertToResponseDTOs(
                taskService.getTasksByUserIdAndPriority(userId, priority)
        );
    }

    // Retrieves tasks by status and priority
    @GetMapping("/tasks/status/{status}/priority/{priority}")
    public List<TaskResponseDTO> getTasksByStatusAndPriority(
            @PathVariable TaskStatus status,
            @PathVariable TaskPriority priority) {

        return convertToResponseDTOs(
                taskService.getTasksByStatusAndPriority(status, priority)
        );
    }

    // Retrieves tasks by user ID, status and priority
    @GetMapping("/tasks/user/{userId}/status/{status}/priority/{priority}")
    public List<TaskResponseDTO> getTasksByUserIdAndStatusAndPriority(
            @PathVariable int userId,
            @PathVariable TaskStatus status,
            @PathVariable TaskPriority priority) {

        return convertToResponseDTOs(
                taskService.getTasksByUserIdAndStatusAndPriority(
                        userId, status, priority
                )
        );
    }

    // Updates an existing task and returns its details
    @PutMapping("/users/{userId}/tasks/{taskId}")
    public TaskResponseDTO updateTask(
            @PathVariable int userId,
            @PathVariable int taskId,
            @Valid @RequestBody TaskRequestDTO request) {

        Task task = taskMapper.toEntity(request);
        task.setId(taskId);

        Task updatedTask = taskService.updateTask(
                userId, task, request.getUserId()
        );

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

    // Converts a list of Task entities into response DTOs
    private List<TaskResponseDTO> convertToResponseDTOs(List<Task> tasks) {

        return tasks.stream()
                .map(taskMapper::toResponseDTO)
                .toList();
    }
}