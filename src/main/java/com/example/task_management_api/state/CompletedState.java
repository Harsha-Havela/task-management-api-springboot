package com.example.task_management_api.state;

import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskStatus;

/**
 * State Pattern: Represents the COMPLETED state.
 * Valid transitions: COMPLETED -> IN_PROGRESS only (reopen task).
 * Same status is allowed (no-op).
 */
public class CompletedState implements TaskState {
    
    @Override
    public void transitionTo(Task task, TaskStatus newStatus) {
        if (!canTransitionTo(newStatus)) {
            throw new IllegalStateException(
                    "Invalid transition from COMPLETED to " + newStatus + 
                    ". Only COMPLETED -> IN_PROGRESS is allowed."
            );
        }
        
        // If transitioning to same status, it's a no-op
        if (newStatus == TaskStatus.COMPLETED) {
            return;
        }
        
        task.setStatus(newStatus);
        
        // Update the task's state object (only IN_PROGRESS is valid here)
        task.setTaskState(new InProgressState());
    }
    
    @Override
    public boolean canTransitionTo(TaskStatus newStatus) {
        // Only allow reopening to IN_PROGRESS or staying completed
        // null is not allowed
        return newStatus == TaskStatus.COMPLETED ||
               newStatus == TaskStatus.IN_PROGRESS;
    }
    
    @Override
    public TaskStatus getStatus() {
        return TaskStatus.COMPLETED;
    }
}
