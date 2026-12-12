package com.example.task_management_api.state;

import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskStatus;

/**
 * State Pattern: Represents the COMPLETED state.
 * Valid transitions: COMPLETED -> IN_PROGRESS (reopen task), COMPLETED -> PENDING, or COMPLETED -> COMPLETED (no change)
 */
public class CompletedState implements TaskState {
    
    @Override
    public void transitionTo(Task task, TaskStatus newStatus) {
        task.setStatus(newStatus);
        
        // Update the task's state object (only IN_PROGRESS and PENDING are valid transitions)
        if (newStatus == TaskStatus.IN_PROGRESS) {
            task.setTaskState(new InProgressState());
        } else if (newStatus == TaskStatus.PENDING) {
            task.setTaskState(new PendingState());
        }
        // If newStatus == COMPLETED, state remains CompletedState (no change needed)
    }
    
    @Override
    public boolean canTransitionTo(TaskStatus newStatus) {
        // Allow reopening to IN_PROGRESS, rolling back to PENDING, or staying completed
        return newStatus == TaskStatus.COMPLETED ||
               newStatus == TaskStatus.IN_PROGRESS ||
               newStatus == TaskStatus.PENDING;
    }
    
    @Override
    public TaskStatus getStatus() {
        return TaskStatus.COMPLETED;
    }
}
