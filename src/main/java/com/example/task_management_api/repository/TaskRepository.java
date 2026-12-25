package com.example.task_management_api.repository;

import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.model.TaskStatus;
import com.example.task_management_api.specification.TaskSpecifications;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Handles task database operations using Spring Data JPA
// Specification Pattern: Uses TaskSpecifications for dynamic query building
@Repository
public class TaskRepository {

    private final TaskJpaRepository taskJpaRepository;

    public TaskRepository(TaskJpaRepository taskJpaRepository) {
        this.taskJpaRepository = taskJpaRepository;
    }

    // Saves a task in MySQL
    public Task save(Task task) {
        return taskJpaRepository.save(task);
    }

    // Retrieves all tasks from MySQL
    public List<Task> findAll() {
        return taskJpaRepository.findAll();
    }

    // Returns all tasks grouped by their assigned user ID
    public Map<Long, Map<Long, Task>> findAllGrouped() {
        Map<Long, Map<Long, Task>> groupedTasks = new HashMap<>();

        for (Task task : taskJpaRepository.findAll()) {
            long userId = task.getUserId();
            long taskId = task.getId();

            groupedTasks.putIfAbsent(userId, new HashMap<>());
            groupedTasks.get(userId).put(taskId, task);
        }

        return groupedTasks;
    }

    // Finds a task using its user ID and task ID
    public Task findById(int userId, int taskId) {
        return taskJpaRepository.findByUser_IdAndId(userId, taskId)
                .orElse(null);
    }

    public Task findById(int taskId) {
        return taskJpaRepository.findById(taskId).orElse(null);
    }

    public List<Task> findPage(TaskStatus status, Integer afterId, int size) {
        PageRequest page = PageRequest.of(0, size);
        if (status == null) {
            return afterId == null
                    ? taskJpaRepository.findAllByOrderByIdDesc(page)
                    : taskJpaRepository.findByIdLessThanOrderByIdDesc(afterId, page);
        }
        return afterId == null
                ? taskJpaRepository.findByStatusOrderByIdDesc(status, page)
                : taskJpaRepository.findByStatusAndIdLessThanOrderByIdDesc(
                        status, afterId, page);
    }

    public long countByUserId(int userId) {
        return taskJpaRepository.countByUser_Id(userId);
    }

    // Specification Pattern: Filter by status using reusable specification
    public List<Task> findByStatus(TaskStatus status) {
        return taskJpaRepository.findAll(TaskSpecifications.hasStatus(status));
    }

    // Specification Pattern: Filter by priority using reusable specification
    public List<Task> findByPriority(TaskPriority priority) {
        return taskJpaRepository.findAll(TaskSpecifications.hasPriority(priority));
    }

    // Specification Pattern: Filter by user ID using reusable specification
    public List<Task> findByUserId(int userId) {
        return taskJpaRepository.findAll(TaskSpecifications.hasUserId(userId));
    }

    // Specification Pattern: Combined filter using AND composition
    public List<Task> findByUserIdAndStatus(int userId, TaskStatus status) {
        Specification<Task> spec = TaskSpecifications.hasUserId(userId)
                .and(TaskSpecifications.hasStatus(status));
        return taskJpaRepository.findAll(spec);
    }

    // Specification Pattern: Combined filter using AND composition
    public List<Task> findByUserIdAndPriority(int userId, TaskPriority priority) {
        Specification<Task> spec = TaskSpecifications.hasUserId(userId)
                .and(TaskSpecifications.hasPriority(priority));
        return taskJpaRepository.findAll(spec);
    }

    // Specification Pattern: Combined filter using AND composition
    public List<Task> findByStatusAndPriority(
            TaskStatus status, TaskPriority priority) {
        Specification<Task> spec = TaskSpecifications.hasStatus(status)
                .and(TaskSpecifications.hasPriority(priority));
        return taskJpaRepository.findAll(spec);
    }

    // Specification Pattern: Combined filter using AND composition  
    public List<Task> findByUserIdAndStatusAndPriority(
            int userId, TaskStatus status, TaskPriority priority) {
        Specification<Task> spec = TaskSpecifications.hasUserId(userId)
                .and(TaskSpecifications.hasStatus(status))
                .and(TaskSpecifications.hasPriority(priority));
        return taskJpaRepository.findAll(spec);
    }

    // Updates task details without changing its owner
    public Task update(int userId, Task updatedTask) {
        Task existingTask = findById(userId, updatedTask.getId());

        if (existingTask == null) {
            return null;
        }

        existingTask.setTitle(updatedTask.getTitle());
        existingTask.setDescription(updatedTask.getDescription());
        existingTask.transitionTo(updatedTask.getStatus());
        existingTask.setPriority(updatedTask.getPriority());
        existingTask.setDueDate(updatedTask.getDueDate());

        return taskJpaRepository.save(existingTask);
    }

    public boolean existsByUserId(int userId) {
        return taskJpaRepository.existsByUser_Id(userId);
    }

    // Deletes a task only when it belongs to the supplied user
    public boolean deleteById(int userId, int taskId) {
        Task existingTask = findById(userId, taskId);

        if (existingTask == null) {
            return false;
        }

        taskJpaRepository.delete(existingTask);
        return true;
    }
}
