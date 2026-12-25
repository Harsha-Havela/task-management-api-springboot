package com.example.task_management_api.repository;

import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.model.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

// Provides database queries for Task entities
// Specification Pattern: Extends JpaSpecificationExecutor for dynamic queries
// Filtering methods removed - now handled by Specifications in TaskRepository
public interface TaskJpaRepository extends JpaRepository<Task, Integer>, 
                                           JpaSpecificationExecutor<Task> {

    // Finds a task by its ID and the ID of its assigned user
    Optional<Task> findByUser_IdAndId(int userId, int taskId);

    List<Task> findAllByOrderByIdDesc(Pageable pageable);

    List<Task> findByIdLessThanOrderByIdDesc(int id, Pageable pageable);

    List<Task> findByStatusOrderByIdDesc(TaskStatus status, Pageable pageable);

    List<Task> findByStatusAndIdLessThanOrderByIdDesc(
            TaskStatus status, int id, Pageable pageable);

    long countByUser_Id(int userId);

    // Checks whether a user has any tasks
    boolean existsByUser_Id(int userId);
}
