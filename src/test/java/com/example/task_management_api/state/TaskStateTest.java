package com.example.task_management_api.state;

import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.model.TaskStatus;
import com.example.task_management_api.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.fail;

/**
 * Tests for State Pattern implementation with proper transition rules:
 * - PENDING -> IN_PROGRESS only
 * - IN_PROGRESS -> PENDING or COMPLETED
 * - COMPLETED -> IN_PROGRESS only
 * - Same status is always allowed (no-op)
 */
class TaskStateTest {

    private User user = new User(1, "testuser", "test@example.com", "password");

    @ParameterizedTest
    @CsvSource({
            "PENDING, IN_PROGRESS, InProgressState",
            "IN_PROGRESS, COMPLETED, CompletedState",
            "IN_PROGRESS, PENDING, PendingState",
            "COMPLETED, IN_PROGRESS, InProgressState"
    })
    void testValidStateTransitions(TaskStatus fromStatus, TaskStatus toStatus, String expectedStateClass) {
        Task task = new Task(1, "Task", "Description", user,
                fromStatus, TaskPriority.HIGH, LocalDate.now());

        assertThat(task.canTransitionTo(toStatus)).isTrue();
        task.transitionTo(toStatus);

        assertThat(task.getStatus()).isEqualTo(toStatus);
        assertThat(task.getTaskState().getClass().getSimpleName()).isEqualTo(expectedStateClass);
    }

    @ParameterizedTest
    @CsvSource({
            "PENDING, PENDING, PendingState",
            "IN_PROGRESS, IN_PROGRESS, InProgressState",
            "COMPLETED, COMPLETED, CompletedState"
    })
    void testSameStatusIsNoOp(TaskStatus status, TaskStatus toStatus, String expectedStateClass) {
        Task task = new Task(1, "Task", "Description", user,
                status, TaskPriority.HIGH, LocalDate.now());

        TaskStatus originalStatus = task.getStatus();
        
        assertThat(task.canTransitionTo(toStatus)).isTrue();
        task.transitionTo(toStatus);

        // Status remains unchanged (no-op)
        assertThat(task.getStatus()).isEqualTo(originalStatus);
        assertThat(task.getTaskState().getClass().getSimpleName()).isEqualTo(expectedStateClass);
    }

    @ParameterizedTest
    @CsvSource({
            "PENDING, COMPLETED",
            "COMPLETED, PENDING"
    })
    void testInvalidTransitionsAreRejected(TaskStatus fromStatus, TaskStatus toStatus) {
        Task task = new Task(1, "Task", "Description", user,
                fromStatus, TaskPriority.HIGH, LocalDate.now());

        assertThat(task.canTransitionTo(toStatus)).isFalse();
        
        assertThatThrownBy(() -> task.transitionTo(toStatus))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Invalid transition from " + fromStatus + " to " + toStatus);
    }

    @Test
    void testStatusRemainsUnchangedAfterRejectedTransition() {
        Task task = new Task(1, "Task", "Description", user,
                TaskStatus.PENDING, TaskPriority.HIGH, LocalDate.now());

        TaskStatus originalStatus = task.getStatus();
        
        try {
            task.transitionTo(TaskStatus.COMPLETED);
            fail("Should have thrown IllegalStateException");
        } catch (IllegalStateException e) {
            // Expected
        }

        // Status should remain unchanged
        assertThat(task.getStatus()).isEqualTo(originalStatus);
        assertThat(task.getTaskState()).isInstanceOf(PendingState.class);
    }

    @Test
    void testSetStatusSynchronizesState() {
        Task task = new Task(1, "Task", "Description", user,
                TaskStatus.PENDING, TaskPriority.HIGH, LocalDate.now());

        task.setStatus(TaskStatus.IN_PROGRESS);
        assertThat(task.getTaskState()).isInstanceOf(InProgressState.class);
        assertThat(task.getTaskState().getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);

        task.setStatus(TaskStatus.COMPLETED);
        assertThat(task.getTaskState()).isInstanceOf(CompletedState.class);
        assertThat(task.getTaskState().getStatus()).isEqualTo(TaskStatus.COMPLETED);

        task.setStatus(TaskStatus.PENDING);
        assertThat(task.getTaskState()).isInstanceOf(PendingState.class);
        assertThat(task.getTaskState().getStatus()).isEqualTo(TaskStatus.PENDING);
    }

    @Test
    void testTaskStateInitializationInConstructor() {
        Task pendingTask = new Task(1, "Task", "Description", user,
                TaskStatus.PENDING, TaskPriority.HIGH, LocalDate.now());
        assertThat(pendingTask.getTaskState()).isNotNull();
        assertThat(pendingTask.getTaskState()).isInstanceOf(PendingState.class);

        Task inProgressTask = new Task(2, "Task", "Description", user,
                TaskStatus.IN_PROGRESS, TaskPriority.HIGH, LocalDate.now());
        assertThat(inProgressTask.getTaskState()).isInstanceOf(InProgressState.class);

        Task completedTask = new Task(3, "Task", "Description", user,
                TaskStatus.COMPLETED, TaskPriority.HIGH, LocalDate.now());
        assertThat(completedTask.getTaskState()).isInstanceOf(CompletedState.class);
    }

    @ParameterizedTest
    @CsvSource({
            "PENDING",
            "IN_PROGRESS",
            "COMPLETED"
    })
    void testStateCannotTransitionToNull(TaskStatus status) {
        TaskState state = TaskStateFactory.createState(status);
        assertThat(state.canTransitionTo(null)).isFalse();
    }

    @Test
    void testTaskStateFactoryPrivateConstructor() throws Exception {
        // Cover the private constructor for 100% coverage
        java.lang.reflect.Constructor<TaskStateFactory> constructor =
                TaskStateFactory.class.getDeclaredConstructor();
        constructor.setAccessible(true);

        assertThat(constructor).isNotNull();
        try {
            constructor.newInstance();
            fail("Expected UnsupportedOperationException");
        } catch (java.lang.reflect.InvocationTargetException e) {
            assertThat(e.getCause()).isInstanceOf(UnsupportedOperationException.class);
            assertThat(e.getCause().getMessage()).isEqualTo("Utility class");
        }
    }

    @Test
    void testPendingStateAllowedTransitions() {
        Task task = new Task(1, "Task", "Description", user,
                TaskStatus.PENDING, TaskPriority.HIGH, LocalDate.now());

        // Allowed
        assertThat(task.canTransitionTo(TaskStatus.PENDING)).isTrue();
        assertThat(task.canTransitionTo(TaskStatus.IN_PROGRESS)).isTrue();
        
        // Not allowed
        assertThat(task.canTransitionTo(TaskStatus.COMPLETED)).isFalse();
    }

    @Test
    void testInProgressStateAllowedTransitions() {
        Task task = new Task(1, "Task", "Description", user,
                TaskStatus.IN_PROGRESS, TaskPriority.HIGH, LocalDate.now());

        // All transitions allowed from IN_PROGRESS
        assertThat(task.canTransitionTo(TaskStatus.PENDING)).isTrue();
        assertThat(task.canTransitionTo(TaskStatus.IN_PROGRESS)).isTrue();
        assertThat(task.canTransitionTo(TaskStatus.COMPLETED)).isTrue();
    }

    @Test
    void testCompletedStateAllowedTransitions() {
        Task task = new Task(1, "Task", "Description", user,
                TaskStatus.COMPLETED, TaskPriority.HIGH, LocalDate.now());

        // Allowed
        assertThat(task.canTransitionTo(TaskStatus.COMPLETED)).isTrue();
        assertThat(task.canTransitionTo(TaskStatus.IN_PROGRESS)).isTrue();
        
        // Not allowed
        assertThat(task.canTransitionTo(TaskStatus.PENDING)).isFalse();
    }

    @Test
    void testTransitionToNullThrowsException() {
        Task task = new Task(1, "Task", "Description", user,
                TaskStatus.IN_PROGRESS, TaskPriority.HIGH, LocalDate.now());

        assertThat(task.canTransitionTo(null)).isFalse();
        
        assertThatThrownBy(() -> task.transitionTo(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Invalid transition from IN_PROGRESS to null");
    }

    @Test
    void testPendingTransitionToNullThrowsException() {
        Task task = new Task(1, "Task", "Description", user,
                TaskStatus.PENDING, TaskPriority.HIGH, LocalDate.now());

        assertThatThrownBy(() -> task.transitionTo(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Invalid transition from PENDING to null");
    }

    @Test
    void testCompletedTransitionToNullThrowsException() {
        Task task = new Task(1, "Task", "Description", user,
                TaskStatus.COMPLETED, TaskPriority.HIGH, LocalDate.now());

        assertThatThrownBy(() -> task.transitionTo(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Invalid transition from COMPLETED to null");
    }
}
