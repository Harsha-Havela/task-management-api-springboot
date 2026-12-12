
package com.example.task_management_api.specification;

import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.model.TaskStatus;
import com.example.task_management_api.model.User;
import com.example.task_management_api.repository.TaskJpaRepository;
import com.example.task_management_api.repository.UserJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

/**
 * Tests for Specification Pattern implementation.
 * Consolidated to remove redundant combine() edge cases while maintaining 100% coverage.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TaskSpecificationsTest {

    @Autowired
    private TaskJpaRepository taskRepository;

    @Autowired
    private UserJpaRepository userRepository;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        taskRepository.deleteAll();
        userRepository.deleteAll();

        user1 = userRepository.save(
                new User(0, "user1", "user1@example.com", "password123"));
        user2 = userRepository.save(
                new User(0, "user2", "user2@example.com", "password456"));

        taskRepository.save(new Task(0, "Task 1", "Description 1", user1,
                TaskStatus.PENDING, TaskPriority.HIGH, LocalDate.now()));
        taskRepository.save(new Task(0, "Task 2", "Description 2", user1,
                TaskStatus.IN_PROGRESS, TaskPriority.MEDIUM, LocalDate.now()));
        taskRepository.save(new Task(0, "Task 3", "Description 3", user2,
                TaskStatus.COMPLETED, TaskPriority.LOW, LocalDate.now()));
        taskRepository.save(new Task(0, "Task 4", "Description 4", user2,
                TaskStatus.PENDING, TaskPriority.HIGH, LocalDate.now()));
    }

    @Test
    void testHasUserIdSpecification() {
        Specification<Task> spec = TaskSpecifications.hasUserId(user1.getId());
        List<Task> tasks = taskRepository.findAll(spec);

        assertThat(tasks).hasSize(2);
        assertThat(tasks).allMatch(task -> task.getUserId() == user1.getId());
    }

    @Test
    void testHasStatusSpecification() {
        Specification<Task> spec = TaskSpecifications.hasStatus(TaskStatus.PENDING);
        List<Task> tasks = taskRepository.findAll(spec);

        assertThat(tasks).hasSize(2);
        assertThat(tasks).allMatch(task -> task.getStatus() == TaskStatus.PENDING);
    }

    @Test
    void testHasPrioritySpecification() {
        Specification<Task> spec = TaskSpecifications.hasPriority(TaskPriority.HIGH);
        List<Task> tasks = taskRepository.findAll(spec);

        assertThat(tasks).hasSize(2);
        assertThat(tasks).allMatch(task -> task.getPriority() == TaskPriority.HIGH);
    }

    @Test
    void testCombinedSpecificationUserAndStatus() {
        Specification<Task> spec = TaskSpecifications.hasUserId(user1.getId())
                .and(TaskSpecifications.hasStatus(TaskStatus.PENDING));

        List<Task> tasks = taskRepository.findAll(spec);

        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getUserId()).isEqualTo(user1.getId());
        assertThat(tasks.get(0).getStatus()).isEqualTo(TaskStatus.PENDING);
    }

    @Test
    void testCombinedSpecificationUserAndPriority() {
        Specification<Task> spec = TaskSpecifications.hasUserId(user2.getId())
                .and(TaskSpecifications.hasPriority(TaskPriority.HIGH));

        List<Task> tasks = taskRepository.findAll(spec);

        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getUserId()).isEqualTo(user2.getId());
        assertThat(tasks.get(0).getPriority()).isEqualTo(TaskPriority.HIGH);
    }

    @Test
    void testCombinedSpecificationStatusAndPriority() {
        Specification<Task> spec = TaskSpecifications.hasStatus(TaskStatus.PENDING)
                .and(TaskSpecifications.hasPriority(TaskPriority.HIGH));

        List<Task> tasks = taskRepository.findAll(spec);

        assertThat(tasks).hasSize(2);
        assertThat(tasks).allMatch(task ->
                task.getStatus() == TaskStatus.PENDING &&
                        task.getPriority() == TaskPriority.HIGH
        );
    }

    @Test
    void testCombinedSpecificationAllThree() {
        Specification<Task> spec = TaskSpecifications.hasUserId(user2.getId())
                .and(TaskSpecifications.hasStatus(TaskStatus.PENDING))
                .and(TaskSpecifications.hasPriority(TaskPriority.HIGH));

        List<Task> tasks = taskRepository.findAll(spec);

        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getUserId()).isEqualTo(user2.getId());
        assertThat(tasks.get(0).getStatus()).isEqualTo(TaskStatus.PENDING);
        assertThat(tasks.get(0).getPriority()).isEqualTo(TaskPriority.HIGH);
    }

    @Test
    void testCombineMethodWithMultipleSpecs() {
        Specification<Task> spec = TaskSpecifications.combine(
                TaskSpecifications.hasUserId(user1.getId()),
                TaskSpecifications.hasStatus(TaskStatus.IN_PROGRESS),
                TaskSpecifications.hasPriority(TaskPriority.MEDIUM)
        );

        List<Task> tasks = taskRepository.findAll(spec);

        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getTitle()).isEqualTo("Task 2");
    }

    @Test
    void testCombineMethodEdgeCases() {
        // Test null array and empty array
        assertThat(TaskSpecifications.combine()).isNull();
        assertThat(TaskSpecifications.combine((Specification<Task>[]) null)).isNull();
        @SuppressWarnings("unchecked")
        Specification<Task>[] emptySpecs = new Specification[0];
        assertThat(TaskSpecifications.combine(emptySpecs)).isNull();

        // Test with nulls mixed with valid specs
        Specification<Task> withNulls = TaskSpecifications.combine(
                null,
                TaskSpecifications.hasUserId(user1.getId()),
                null,
                TaskSpecifications.hasStatus(TaskStatus.PENDING)
        );
        List<Task> tasks = taskRepository.findAll(withNulls);
        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getTitle()).isEqualTo("Task 1");

        // Test with only nulls
        assertThat(TaskSpecifications.combine(null, null, null)).isNull();
    }

    @Test
    void testOrSpecification() {
        Specification<Task> spec = TaskSpecifications.hasStatus(TaskStatus.PENDING)
                .or(TaskSpecifications.hasStatus(TaskStatus.COMPLETED));

        List<Task> tasks = taskRepository.findAll(spec);

        assertThat(tasks).hasSize(3);
        assertThat(tasks).allMatch(task ->
                task.getStatus() == TaskStatus.PENDING ||
                        task.getStatus() == TaskStatus.COMPLETED
        );
    }

    @Test
    void testTaskSpecificationsPrivateConstructor() throws Exception {
        // Cover the private constructor for 100% coverage
        java.lang.reflect.Constructor<TaskSpecifications> constructor =
                TaskSpecifications.class.getDeclaredConstructor();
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
