package com.example.task_management_api.service;

import com.example.task_management_api.exception.ResourceNotFoundException;
import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.model.TaskStatus;
import com.example.task_management_api.model.User;
import com.example.task_management_api.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

// Handles the business logic for tasks
@Service
public class TaskService implements TaskExistenceChecker {

    private final TaskRepository taskRepository;
    private final UserService userService;

    public TaskService(TaskRepository taskRepository, UserService userService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
    }

    // Creates a task after retrieving its actual User entity
    public Task createTask(Task task, int userId) {
        User user = userService.getUserById(userId);
        task.setUser(user);
        return taskRepository.save(task);
    }

    public Map<Long, Map<Long, Task>> getAllTasks() {
        return taskRepository.findAllGrouped();
    }

    // Returns a task only if it belongs to the supplied user
    public Task getTaskById(int userId, int taskId) {
        userService.getUserById(userId);

        Task task = taskRepository.findById(userId, taskId);
        if (task == null) {
            throw new ResourceNotFoundException("Task not found");
        }

        return task;
    }

    public Task getTaskById(int taskId) {
        Task task = taskRepository.findById(taskId);
        if (task == null) {
            throw new ResourceNotFoundException("Task not found");
        }
        return task;
    }

    public List<Task> getTasksByStatus(TaskStatus status) {
        return taskRepository.findByStatus(status);
    }

    public List<Task> getTasksByPriority(TaskPriority priority) {
        return taskRepository.findByPriority(priority);
    }

    public List<Task> getTasksByUserId(int userId) {
        userService.getUserById(userId);
        return taskRepository.findByUserId(userId);
    }

    public List<Task> getTasksByUserIdAndStatus(int userId, TaskStatus status) {
        userService.getUserById(userId);
        return taskRepository.findByUserIdAndStatus(userId, status);
    }

    public List<Task> getTasksByUserIdAndPriority(int userId, TaskPriority priority) {
        userService.getUserById(userId);
        return taskRepository.findByUserIdAndPriority(userId, priority);
    }

    public List<Task> getTasksByStatusAndPriority(
            TaskStatus status, TaskPriority priority) {
        return taskRepository.findByStatusAndPriority(status, priority);
    }

    public List<Task> getTasksByUserIdAndStatusAndPriority(
            int userId, TaskStatus status, TaskPriority priority) {
        userService.getUserById(userId);
        return taskRepository.findByUserIdAndStatusAndPriority(
                userId, status, priority);
    }

// Updates task details while preventing a change of ownership
public Task updateTask(int userId, Task task, int requestedUserId) {
    Task existingTask = taskRepository.findById(userId, task.getId());

    if (existingTask == null) {
        throw new ResourceNotFoundException("Task not found");
    }

    if (existingTask.getUserId() != requestedUserId) {
        throw new IllegalArgumentException("Cannot change task ownership");
    }

    Task updatedTask = taskRepository.update(userId, task);

    if (updatedTask == null) {
        throw new ResourceNotFoundException("Task not found");
    }

    return updatedTask;
}

    public void deleteTask(int userId, int taskId) {
        userService.getUserById(userId);

        Task task = taskRepository.findById(userId, taskId);
        if (task == null) {
            throw new ResourceNotFoundException("Task not found");
        }

        taskRepository.deleteById(userId, taskId);
    }

    @Override
    public boolean hasTasksForUser(int userId) {
        return taskRepository.existsByUserId(userId);
    }
}
