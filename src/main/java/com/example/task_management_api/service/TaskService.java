
package com.example.task_management_api.service;

import com.example.task_management_api.exception.ResourceNotFoundException;
import com.example.task_management_api.model.Task;
import com.example.task_management_api.repository.TaskRepository;
import com.example.task_management_api.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

// Handles the business logic for tasks
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    // Constructor injection for both repositories
    public TaskService(TaskRepository taskRepository, UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    // Creates a task only if the assigned user exists
    public Task createTask(Task task) {

        if (userRepository.findById(task.getUserId()) == null) {
            throw new ResourceNotFoundException("Assigned user not found");
        }

        return taskRepository.save(task);
    }

    // Retrieves all tasks grouped by user ID
    public Map<Long, Map<Long, Task>> getAllTasks() {
        return taskRepository.findAllGrouped();
    }

    // Returns a task by userId and taskId after checking that the user and task exist
    public Task getTaskById(int userId, int taskId) {

        // Check whether the user is registered
        if (userRepository.findById(userId) == null) {
            throw new ResourceNotFoundException("User not found");
        }

        // Find the task belonging to that user
        Task task = taskRepository.findById(userId, taskId);

        if (task == null) {
            throw new ResourceNotFoundException("Task not found");
        }

        return task;
    }

    // Retrieves tasks filtered by a valid status
    public List<Task> getTasksByStatus(String status) {

        if (!status.matches("PENDING|IN_PROGRESS|COMPLETED")) {
            throw new IllegalArgumentException(
                    "Status must be PENDING, IN_PROGRESS, or COMPLETED"
            );
        }

        return taskRepository.findByStatus(status);
    }

    // Retrieves all tasks assigned to a particular user
    public List<Task> getTasksByUserId(int userId) {

        if (userRepository.findById(userId) == null) {
            throw new ResourceNotFoundException("User not found");
        }

        return taskRepository.findByUserId(userId);
    }

    // Updates an existing task after validating its existence, ownership and assigned user
    public Task updateTask(int userId, Task task) {

        Task existingTask = taskRepository.findById(userId, task.getId());

        if (existingTask == null) {
            throw new ResourceNotFoundException("Task not found");
        }

        // Prevent changing task ownership
        if (existingTask.getUserId() != task.getUserId()) {
            throw new IllegalArgumentException("Cannot change task ownership");
        }

        if (userRepository.findById(task.getUserId()) == null) {
            throw new ResourceNotFoundException("Assigned user not found");
        }

        return taskRepository.update(userId, task);
    }

    // Deletes a task after checking whether the user and task exist
    public boolean deleteTask(int userId, int taskId) {

        // Check whether the user is registered
        if (userRepository.findById(userId) == null) {
            throw new ResourceNotFoundException("User not found");
        }

        // Check whether the task exists for that user
        Task task = taskRepository.findById(userId, taskId);

        if (task == null) {
            throw new ResourceNotFoundException("Task not found");
        }

        return taskRepository.deleteById(userId, taskId);
    }
}
