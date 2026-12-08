
package com.example.task_management_api.repository;

import com.example.task_management_api.model.Task;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Marks this class as a Spring repository component
@Repository
public class TaskRepository {

    // Nested HashMap: Outer key is userId, inner key is taskId
    private Map<Long, Map<Long, Task>> userTasks = new HashMap<>();

    // Tracks the next task ID for each user independently
    private Map<Long, Long> nextTaskIdPerUser = new HashMap<>();

    // Adds a new task with a user-specific automatically generated ID
    public Task save(Task task) {
        long userId = task.getUserId();
        
        // Initialize user's task map if it doesn't exist
        userTasks.putIfAbsent(userId, new HashMap<>());
        
        // Get or initialize the next task ID for this user
        long taskId = nextTaskIdPerUser.getOrDefault(userId, 1L);
        
        task.setId((int) taskId);
        userTasks.get(userId).put(taskId, task);
        
        // Increment the next task ID for this user
        nextTaskIdPerUser.put(userId, taskId + 1);
        
        return task;
    }

    // Returns all tasks stored in the repository across all users
    public List<Task> findAll() {
        List<Task> allTasks = new ArrayList<>();
        
        for (Map<Long, Task> userTaskMap : userTasks.values()) {
            allTasks.addAll(userTaskMap.values());
        }
        
        return allTasks;
    }

    // Returns all tasks grouped by user ID
    public Map<Long, Map<Long, Task>> findAllGrouped() {
        return userTasks;
    }

    // Finds and returns a task using both userId and taskId
    public Task findById(int userId, int taskId) {
        Map<Long, Task> userTaskMap = userTasks.get((long) userId);
        
        if (userTaskMap == null) {
            return null;
        }
        
        return userTaskMap.get((long) taskId);
    }

    // Finds all tasks matching the given status across all users
    public List<Task> findByStatus(String status) {
        List<Task> result = new ArrayList<>();

        for (Map<Long, Task> userTaskMap : userTasks.values()) {
            for (Task task : userTaskMap.values()) {
                if (task.getStatus().equalsIgnoreCase(status)) {
                    result.add(task);
                }
            }
        }

        return result;
    }

    // Finds all tasks assigned to a particular user
    public List<Task> findByUserId(int userId) {
        Map<Long, Task> userTaskMap = userTasks.get((long) userId);
        
        if (userTaskMap == null) {
            return new ArrayList<>();
        }
        
        return new ArrayList<>(userTaskMap.values());
    }

    // Updates the details of an existing task
    public Task update(int userId, Task updatedTask) {
        Task existingTask = findById(userId, updatedTask.getId());

        if (existingTask != null) {
            existingTask.setTitle(updatedTask.getTitle());
            existingTask.setDescription(updatedTask.getDescription());
            existingTask.setStatus(updatedTask.getStatus());
            existingTask.setUserId(updatedTask.getUserId());

            return existingTask;
        }

        return null;
    }

    // Checks whether a user has any assigned tasks
    public boolean existsByUserId(int userId) {
        Map<Long, Task> userTaskMap = userTasks.get((long) userId);
        return userTaskMap != null && !userTaskMap.isEmpty();
    }

    // Removes a task using both userId and taskId
    public boolean deleteById(int userId, int taskId) {
        Map<Long, Task> userTaskMap = userTasks.get((long) userId);
        
        if (userTaskMap == null) {
            return false;
        }
        
        Task removed = userTaskMap.remove((long) taskId);
        return removed != null;
    }
}
