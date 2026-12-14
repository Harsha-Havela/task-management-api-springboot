
package com.example.task_management_api.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    private Task task;
    private User user;

    @BeforeEach
    void setUp() {
        user = new User(
                1,
                "Harsha",
                "harsha@example.com",
                "hashedPassword"
        );

        task = new Task(
                1,
                "Complete API",
                "Finish Task Management API",
                user,
                TaskStatus.PENDING,
                TaskPriority.HIGH,
                LocalDate.of(2026, 12, 15)
        );
    }

    @Test
    void shouldCreateTaskAndVerifyAllFields() {
        assertEquals(1, task.getId());
        assertEquals("Complete API", task.getTitle());
        assertEquals("Finish Task Management API", task.getDescription());
        assertSame(user, task.getUser());
        assertEquals(TaskStatus.PENDING, task.getStatus());
        assertEquals(TaskPriority.HIGH, task.getPriority());
        assertEquals(LocalDate.of(2026, 12, 15), task.getDueDate());
        assertEquals(1, task.getUserId());
    }

    @Test
    void shouldSetAndGetAllTaskFields() {
        User anotherUser = new User(
                2,
                "Another User",
                "another@example.com",
                "passwordHash"
        );

        task.setId(10);
        task.setTitle("Updated Task");
        task.setDescription("Updated Description");
        task.setUser(anotherUser);
        task.setStatus(TaskStatus.COMPLETED);
        task.setPriority(TaskPriority.LOW);
        task.setDueDate(LocalDate.of(2026, 12, 20));

        assertEquals(10, task.getId());
        assertEquals("Updated Task", task.getTitle());
        assertEquals("Updated Description", task.getDescription());
        assertSame(anotherUser, task.getUser());
        assertEquals(TaskStatus.COMPLETED, task.getStatus());
        assertEquals(TaskPriority.LOW, task.getPriority());
        assertEquals(LocalDate.of(2026, 12, 20), task.getDueDate());
    }

    @Test
    void shouldReturnZeroWhenTaskHasNoUser() {
        task.setUser(null);

        assertEquals(0, task.getUserId());
    }

    @Test
    void shouldInitializeTaskStateFromStatus() {
        assertNotNull(task.getTaskState());
        assertEquals(TaskStatus.PENDING, task.getTaskState().getStatus());
    }

    @Test
    void shouldTransitionToValidState() {
        assertTrue(task.canTransitionTo(TaskStatus.IN_PROGRESS));
        task.transitionTo(TaskStatus.IN_PROGRESS);
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
    }

    @Test
    void shouldThrowExceptionForInvalidTransition() {
        // State Pattern enforces proper transition rules
        // PENDING can only transition to IN_PROGRESS, not COMPLETED
        
        // Verify canTransitionTo correctly identifies invalid transition
        assertFalse(task.canTransitionTo(TaskStatus.COMPLETED));
        
        // Verify attempting invalid transition throws exception
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> task.transitionTo(TaskStatus.COMPLETED)
        );
        
        // Verify exception message contains transition details
        assertTrue(exception.getMessage().contains("Invalid transition from PENDING to COMPLETED"));
        
        // Verify status remains unchanged after rejected transition
        assertEquals(TaskStatus.PENDING, task.getStatus());
    }

    @Test
    void shouldSynchronizeStateWhenStatusChanges() {
        task.setStatus(TaskStatus.COMPLETED);
        assertEquals(TaskStatus.COMPLETED, task.getStatus());
        assertNotNull(task.getTaskState());
    }

    @Test
    void shouldAllowSameStatusTransition() {
        // Transitioning to the same status should be a no-op (allowed but does nothing)
        assertTrue(task.canTransitionTo(TaskStatus.PENDING));
        assertDoesNotThrow(() -> task.transitionTo(TaskStatus.PENDING));
        assertEquals(TaskStatus.PENDING, task.getStatus());
    }

    @Test
    void shouldRejectCompletedToPendingTransition() {
        // First, transition to COMPLETED state
        task.transitionTo(TaskStatus.IN_PROGRESS);
        task.transitionTo(TaskStatus.COMPLETED);
        
        // Now try invalid transition: COMPLETED → PENDING
        assertFalse(task.canTransitionTo(TaskStatus.PENDING));
        
        IllegalStateException exception = assertThrows(
            IllegalStateException.class,
            () -> task.transitionTo(TaskStatus.PENDING)
        );
        
        assertTrue(exception.getMessage().contains("Invalid transition from COMPLETED to PENDING"));
        assertEquals(TaskStatus.COMPLETED, task.getStatus());
    }

    @Test
    void shouldAllowCompletedToInProgressTransition() {
        // Transition to COMPLETED
        task.transitionTo(TaskStatus.IN_PROGRESS);
        task.transitionTo(TaskStatus.COMPLETED);
        
        // COMPLETED → IN_PROGRESS is allowed (reopen task)
        assertTrue(task.canTransitionTo(TaskStatus.IN_PROGRESS));
        assertDoesNotThrow(() -> task.transitionTo(TaskStatus.IN_PROGRESS));
        assertEquals(TaskStatus.IN_PROGRESS, task.getStatus());
    }

    @Test
    void shouldAllowInProgressToAnyValidStatus() {
        // Transition to IN_PROGRESS
        task.transitionTo(TaskStatus.IN_PROGRESS);
        
        // IN_PROGRESS can go to PENDING (rollback)
        assertTrue(task.canTransitionTo(TaskStatus.PENDING));
        
        // IN_PROGRESS can stay IN_PROGRESS
        assertTrue(task.canTransitionTo(TaskStatus.IN_PROGRESS));
        
        // IN_PROGRESS can go to COMPLETED
        assertTrue(task.canTransitionTo(TaskStatus.COMPLETED));
    }
}
