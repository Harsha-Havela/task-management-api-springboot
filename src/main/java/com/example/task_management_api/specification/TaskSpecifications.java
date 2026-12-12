
package com.example.task_management_api.specification;

import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.model.TaskStatus;
import org.springframework.data.jpa.domain.Specification;

/**
 * Specification Pattern: Provides reusable, composable query specifications.
 * These can be combined using AND/OR logic to create complex queries.
 */
public class TaskSpecifications {

    // Private constructor to prevent instantiation
    private TaskSpecifications() {
        throw new UnsupportedOperationException("Utility class");
    }

    /**
     * Specification for filtering tasks by user ID.
     */
    public static Specification<Task> hasUserId(int userId) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("user").get("id"), userId);
    }

    /**
     * Specification for filtering tasks by status.
     */
    public static Specification<Task> hasStatus(TaskStatus status) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("status"), status);
    }

    /**
     * Specification for filtering tasks by priority.
     */
    public static Specification<Task> hasPriority(TaskPriority priority) {
        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("priority"), priority);
    }

    /**
     * Combines multiple non-null specifications using AND logic.
     * Returns null when the array is null, empty, or contains only null values.
     */
    @SafeVarargs
    public static Specification<Task> combine(Specification<Task>... specs) {
        if (specs == null || specs.length == 0) {
            return null;
        }

        Specification<Task> result = null;

        for (Specification<Task> spec : specs) {
            if (spec != null) {
                result = (result == null) ? spec : result.and(spec);
            }
        }

        return result;
    }
}
