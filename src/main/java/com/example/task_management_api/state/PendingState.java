package com.example.task_management_api.state;

import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskStatus;

/**
 * State Pattern: Represents the PENDING state.
 * Valid transitions: PENDING -> IN_PROGRESS only.
 * Same status is allowed (no-op).
 */
public class PendingState implements TaskState {
    
    @Override
    public void transitionTo(Task task, TaskStatus newStatus) {
        if (!canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                    "Invalid transition from PENDING to " + newStatus + 
                    ". Only PENDING -> IN_PROGRESS is allowed."
            );
        }
        
        // If transitioning to same status, it's a no-op
        if (newStatus == TaskStatus.PENDING) {
            return;
        }
        
        task.setStatus(newStatus);
        
        // Update the task's state object (only IN_PROGRESS is valid here)
        task.setTaskState(new InProgressState());
    }
    
    @Override
    public boolean canTransitionTo(TaskStatus newStatus) {
        // Only allow PENDING -> IN_PROGRESS or staying in PENDING
        // null is not allowed
        return newStatus == TaskStatus.PENDING ||
               newStatus == TaskStatus.IN_PROGRESS;
    }
    
    @Override
    public TaskStatus getStatus() {
        return TaskStatus.PENDING;
    }
}
