package com.example.task_management_api.state;

import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskStatus;

/**
 * State Pattern: Represents the PENDING state.
 * Valid transitions: PENDING -> IN_PROGRESS, PENDING -> COMPLETED, or PENDING -> PENDING (no change)
 */
public class PendingState implements TaskState {
    
    @Override
    public void transitionTo(Task task, TaskStatus newStatus) {
        task.setStatus(newStatus);
        
        // Update the task's state object based on the new status
        if (newStatus == TaskStatus.IN_PROGRESS) {
            task.setTaskState(new InProgressState());
        } else if (newStatus == TaskStatus.COMPLETED) {
            task.setTaskState(new CompletedState());
        }
        // If newStatus == PENDING, state remains PendingState (no change needed)
    }
    
    @Override
    public boolean canTransitionTo(TaskStatus newStatus) {
        // Allow staying in same state, transitioning to IN_PROGRESS, or completing directly
        return newStatus == TaskStatus.PENDING ||
               newStatus == TaskStatus.IN_PROGRESS || 
               newStatus == TaskStatus.COMPLETED;
    }
    
    @Override
    public TaskStatus getStatus() {
        return TaskStatus.PENDING;
    }
}
