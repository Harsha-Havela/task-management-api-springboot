package com.example.task_management_api.state;

import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskStatus;

/**
 * State Pattern: Defines the interface for task states.
 * Each state knows its valid transitions and can validate them.
 */
public interface TaskState {
    
    /**
     * Transitions the task to the next state if valid.
     * @param task The task to transition
     * @param newStatus The new status to transition to
     * @throws IllegalStateException if the transition is not valid
     */
    void transitionTo(Task task, TaskStatus newStatus);
    
    /**
     * Checks if a transition to the given status is valid.
     */
    boolean canTransitionTo(TaskStatus newStatus);
    
    /**
     * Returns the current status represented by this state.
     */
    TaskStatus getStatus();
}
