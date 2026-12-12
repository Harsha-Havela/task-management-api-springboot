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
import static org.assertj.core.api.Assertions.fail;

/**
 * Tests for State Pattern implementation.
 * Consolidated to remove redundant transition tests while maintaining 100% coverage.
 */
class TaskStateTest {

    private User user = new User(1, "testuser", "test@example.com", "password");

    @ParameterizedTest
    @CsvSource({
            "PENDING, IN_PROGRESS, InProgressState",
            "PENDING, COMPLETED, CompletedState",
            "PENDING, PENDING, PendingState",
            "IN_PROGRESS, COMPLETED, CompletedState",
            "IN_PROGRESS, PENDING, PendingState",
            "IN_PROGRESS, IN_PROGRESS, InProgressState",
            "COMPLETED, IN_PROGRESS, InProgressState",
            "COMPLETED, PENDING, PendingState",
            "COMPLETED, COMPLETED, CompletedState"
    })
    void testStateTransitions(TaskStatus fromStatus, TaskStatus toStatus, String expectedStateClass) {
        Task task = new Task(1, "Task", "Description", user,
                fromStatus, TaskPriority.HIGH, LocalDate.now());

        assertThat(task.canTransitionTo(toStatus)).isTrue();
        task.transitionTo(toStatus);

        assertThat(task.getStatus()).isEqualTo(toStatus);
        assertThat(task.getTaskState().getClass().getSimpleName()).isEqualTo(expectedStateClass);
    }

    @ParameterizedTest
    @CsvSource({
            "PENDING, PENDING",
            "PENDING, IN_PROGRESS",
            "PENDING, COMPLETED",
            "IN_PROGRESS, PENDING",
            "IN_PROGRESS, IN_PROGRESS",
            "IN_PROGRESS, COMPLETED",
            "COMPLETED, PENDING",
            "COMPLETED, IN_PROGRESS",
            "COMPLETED, COMPLETED"
    })
    void testAllTransitionsAreAllowed(TaskStatus fromStatus, TaskStatus toStatus) {
        Task task = new Task(1, "Task", "Description", user,
                fromStatus, TaskPriority.HIGH, LocalDate.now());

        assertThat(task.canTransitionTo(toStatus)).isTrue();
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
}
