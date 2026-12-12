package com.example.task_management_api.state;

import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskStatus;

/**
 * State Pattern: Represents the IN_PROGRESS state.
 * Valid transitions: IN_PROGRESS -> COMPLETED, IN_PROGRESS -> PENDING (rollback), or IN_PROGRESS -> IN_PROGRESS (no change)
 */
public class InProgressState implements TaskState {
    
    @Override
    public void transitionTo(Task task, TaskStatus newStatus) {
        task.setStatus(newStatus);
        
        // Update the task's state object based on the new status
        if (newStatus == TaskStatus.PENDING) {
            task.setTaskState(new PendingState());
        } else if (newStatus == TaskStatus.COMPLETED) {
            task.setTaskState(new CompletedState());
        }
        // If newStatus == IN_PROGRESS, state remains InProgressState (no change needed)
    }
    
    @Override
    public boolean canTransitionTo(TaskStatus newStatus) {
        // Allow staying in same state, completing, or rolling back to pending
        return newStatus == TaskStatus.IN_PROGRESS ||
               newStatus == TaskStatus.COMPLETED || 
               newStatus == TaskStatus.PENDING; // Allow rollback
    }
    
    @Override
    public TaskStatus getStatus() {
        return TaskStatus.IN_PROGRESS;
    }
}
