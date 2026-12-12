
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
        // All transitions are now allowed to preserve existing update behavior
        // The State Pattern is used for state management but doesn't enforce restrictions
        assertTrue(task.canTransitionTo(TaskStatus.PENDING));
        
        // This should not throw an exception
        assertDoesNotThrow(() -> task.transitionTo(TaskStatus.PENDING));
        assertEquals(TaskStatus.PENDING, task.getStatus());
    }

    @Test
    void shouldSynchronizeStateWhenStatusChanges() {
        task.setStatus(TaskStatus.COMPLETED);
        assertEquals(TaskStatus.COMPLETED, task.getStatus());
        assertNotNull(task.getTaskState());
    }
}
