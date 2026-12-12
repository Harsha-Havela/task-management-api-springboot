package com.example.task_management_api.model;

import com.example.task_management_api.state.PendingState;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests Task model's integration with State Pattern.
 */
class TaskStateIntegrationTest {

    @Test
    void testDefaultConstructorInitializesState() {
        // Create via reflection to test protected constructor
        Task task = new Task();
        
        // State should be initialized even with null status
        assertNotNull(task.getTaskState());
        assertInstanceOf(PendingState.class, task.getTaskState());
    }

    @Test
    void testTaskWithNullStatusGetsTaskState() {
        User user = new User(1, "test", "test@example.com", "pass");
        Task task = new Task(1, "Task", "Desc", user, TaskStatus.PENDING, TaskPriority.HIGH, LocalDate.now());
        
        // Set status to null to test state creation
        task.setStatus(null);
        
        // getTaskState should handle null status
        assertNotNull(task.getTaskState());
    }

    @Test
    void testSetStatusWithNullDoesNotCrash() {
        User user = new User(1, "test", "test@example.com", "pass");
        Task task = new Task(1, "Task", "Desc", user, TaskStatus.PENDING, TaskPriority.HIGH, LocalDate.now());
        
        // Should not throw exception
        assertDoesNotThrow(() -> task.setStatus(null));
    }

    @Test
    void testGetTaskStateWhenStateIsNull() {
        User user = new User(1, "test", "test@example.com", "pass");
        Task task = new Task(1, "Task", "Desc", user, TaskStatus.IN_PROGRESS, TaskPriority.HIGH, LocalDate.now());
        
        // Set the internal state to null to test lazy initialization
        task.setTaskState(null);
        
        // getTaskState should recreate state
        assertNotNull(task.getTaskState());
    }
}
