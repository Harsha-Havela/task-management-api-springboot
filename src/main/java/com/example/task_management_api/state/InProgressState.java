package com.example.task_management_api.state;

import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskStatus;

/**
 * State Pattern: Represents the IN_PROGRESS state.
 * Valid transitions: IN_PROGRESS -> PENDING (rollback) or IN_PROGRESS -> COMPLETED.
 * Same status is allowed (no-op).
 */
public class InProgressState implements TaskState {
    
    @Override
    public void transitionTo(Task task, TaskStatus newStatus) {
        if (!canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                    "Invalid transition from IN_PROGRESS to " + newStatus + 
                    ". Only IN_PROGRESS -> PENDING or IN_PROGRESS -> COMPLETED is allowed."
            );
        }
        
        // If transitioning to same status, it's a no-op
        if (newStatus == TaskStatus.IN_PROGRESS) {
            return;
        }
        
        task.setStatus(newStatus);
        
        // Update the task's state object based on the new status
        if (newStatus == TaskStatus.PENDING) {
            task.setTaskState(new PendingState());
        } else {
            // Must be COMPLETED (validated by canTransitionTo)
            task.setTaskState(new CompletedState());
        }
    }
    
    @Override
    public boolean canTransitionTo(TaskStatus newStatus) {
        // Allow staying in same state, completing, or rolling back to pending
        // null is not allowed
        return newStatus == TaskStatus.IN_PROGRESS ||
               newStatus == TaskStatus.COMPLETED || 
               newStatus == TaskStatus.PENDING;
    }
    
    @Override
    public TaskStatus getStatus() {
        return TaskStatus.IN_PROGRESS;
    }
}
