
package com.example.task_management_api.controller;

import com.example.task_management_api.dto.TaskRequestDTO;
import com.example.task_management_api.dto.TaskPageResponseDTO;
import com.example.task_management_api.dto.TaskResponseDTO;
import com.example.task_management_api.exception.ResourceNotFoundException;
import com.example.task_management_api.mapper.TaskMapper;
import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskStatus;
import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.service.TaskService;
import com.example.task_management_api.service.IdempotentTaskCreationService;
import com.example.task_management_api.service.TaskPaginationService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

// Handles HTTP requests related to tasks
@RestController
@RequestMapping("/api")
public class TaskController {

    private final TaskService taskService;
    private final TaskMapper taskMapper;
    private final IdempotentTaskCreationService idempotentTaskCreationService;
    private final TaskPaginationService taskPaginationService;

    // Constructor injection for TaskService and TaskMapper
    public TaskController(TaskService taskService, TaskMapper taskMapper,
                          IdempotentTaskCreationService idempotentTaskCreationService,
                          TaskPaginationService taskPaginationService) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;
        this.idempotentTaskCreationService = idempotentTaskCreationService;
        this.taskPaginationService = taskPaginationService;
    }

    // Creates a new task and returns its details
    @PostMapping("/tasks")
    public ResponseEntity<TaskResponseDTO> createTask(
            @AuthenticationPrincipal Jwt jwt,
            @RequestHeader(name = "Idempotency-Key", required = false) String key,
            @Valid @RequestBody TaskRequestDTO request) {
        
        // Extract authenticated user ID from JWT token
        int authenticatedUserId = Integer.parseInt(jwt.getSubject());
        
        // Security: userId in body MUST match JWT token
        if (request.getUserId() != authenticatedUserId) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "You can only create tasks for yourself. Task userId must match your authentication.");
        }
        
        if (key == null || key.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Idempotency-Key header is required");
        }
        try {
            key = UUID.fromString(key).toString();
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Idempotency-Key must be a UUID");
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(idempotentTaskCreationService.create(key, request));
    }

    @GetMapping("/tasks")
    public TaskPageResponseDTO getTasks(
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(required = false) String after,
            @RequestParam(required = false) TaskStatus status) {
        return taskPaginationService.getPage(limit, after, status);
    }

    // Retrieves a specific task using userId and taskId
    @GetMapping("/users/{userId}/tasks/{taskId}")
    public TaskResponseDTO getTaskById(
            @PathVariable int userId,
            @PathVariable int taskId) {

        Task task = taskService.getTaskById(taskId);
        if (task.getUserId() != userId) {
            throw new ResourceNotFoundException("Task not found");
        }

        return taskMapper.toResponseDTO(task);
    }

    @GetMapping("/tasks/{taskId}")
    public TaskResponseDTO getTaskById(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable int taskId) {

        int authenticatedUserId = Integer.parseInt(jwt.getSubject());
        Task task = taskService.getTaskById(taskId);

        if (task.getUserId() != authenticatedUserId) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot view another user's task"
            );
        }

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

    // Updates a task only if it belongs to the authenticated user
    @PutMapping("/users/{userId}/tasks/{taskId}")
    public TaskResponseDTO updateTask(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable int userId,
            @PathVariable int taskId,
            @Valid @RequestBody TaskRequestDTO request) {

        int authenticatedUserId = Integer.parseInt(jwt.getSubject());

        if (authenticatedUserId != userId) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot update another user's task"
            );
        }

        Task task = taskMapper.toEntity(request);
        task.setId(taskId);

        Task updatedTask = taskService.updateTask(
                userId, task, authenticatedUserId
        );

        return taskMapper.toResponseDTO(updatedTask);
    }

    // Deletes a task only if it belongs to the authenticated user
    @DeleteMapping("/users/{userId}/tasks/{taskId}")
    public ResponseEntity<Void> deleteTask(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable int userId,
            @PathVariable int taskId) {

        int authenticatedUserId = Integer.parseInt(jwt.getSubject());

        if (authenticatedUserId != userId) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot delete another user's task"
            );
        }

        taskService.deleteTask(authenticatedUserId, taskId);

        return ResponseEntity.noContent().build();
    }

    // Converts a list of Task entities into response DTOs
    private List<TaskResponseDTO> convertToResponseDTOs(List<Task> tasks) {

        return tasks.stream()
                .map(taskMapper::toResponseDTO)
                .toList();
    }
}
