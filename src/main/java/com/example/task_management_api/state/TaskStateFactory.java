package com.example.task_management_api.state;

import com.example.task_management_api.model.TaskStatus;

/**
 * Factory for creating TaskState instances based on TaskStatus.
 * This simplifies state creation and maintains the State Pattern.
 */
public class TaskStateFactory {
    
    // Private constructor to prevent instantiation
    private TaskStateFactory() {
        throw new UnsupportedOperationException("Utility class");
    }
    
    public static TaskState createState(TaskStatus status) {
        if (status == null) {
            return new PendingState(); // Default state
        }
        
        return switch (status) {
            case PENDING -> new PendingState();
            case IN_PROGRESS -> new InProgressState();
            case COMPLETED -> new CompletedState();
        };
    }
}
