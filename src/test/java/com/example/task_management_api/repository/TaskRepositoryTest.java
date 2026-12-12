package com.example.task_management_api.repository;

import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.model.TaskStatus;
import com.example.task_management_api.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@Import(TaskRepository.class)
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserJpaRepository userJpaRepository;

    private User user;
    private User secondUser;

    @BeforeEach
    void setUp() {

        user = new User();
        user.setName("Harsha");
        user.setEmail("harsha@example.com");
        user.setPasswordHash("hash");
        user = userJpaRepository.save(user);

        secondUser = new User();
        secondUser.setName("User Two");
        secondUser.setEmail("second@example.com");
        secondUser.setPasswordHash("hash");
        secondUser = userJpaRepository.save(secondUser);
    }

    private Task createTask(
            User owner,
            String title,
            TaskStatus status,
            TaskPriority priority) {

        Task task = new Task(
                0,
                title,
                "Description",
                owner,
                status,
                priority,
                LocalDate.of(2026, 12, 20)
        );

        return taskRepository.save(task);
    }

    @Test
    void save_shouldStoreTask() {

        Task saved = createTask(
                user, "Task One",
                TaskStatus.PENDING, TaskPriority.HIGH
        );

        assertNotNull(saved.getId());
        assertEquals("Task One", saved.getTitle());
        assertEquals(user.getId(), saved.getUserId());
    }

    @Test
    void findAll_shouldReturnAllTasks() {
        createTask(user, "Task One", TaskStatus.PENDING, TaskPriority.HIGH);
        createTask(secondUser, "Task Two", TaskStatus.COMPLETED, TaskPriority.LOW);

        assertEquals(2, taskRepository.findAll().size());
    }

    @Test
    void findAll_shouldReturnEmptyListWhenNoTasksExist() {
        assertTrue(taskRepository.findAll().isEmpty());
    }

    @Test
    void findAllGrouped_shouldGroupTasksByUserId() {
        Task first = createTask(
                user, "Task One", TaskStatus.PENDING, TaskPriority.HIGH
        );
        Task second = createTask(
                secondUser, "Task Two", TaskStatus.COMPLETED, TaskPriority.LOW
        );

        Map<Long, Map<Long, Task>> grouped = taskRepository.findAllGrouped();
        assertEquals(2, grouped.size());
        assertTrue(grouped.get((long) user.getId()).containsKey((long) first.getId()));
        assertTrue(grouped.get((long) secondUser.getId()).containsKey((long) second.getId()));
    }

    @Test
    void findAllGrouped_shouldReturnEmptyMapWhenNoTasksExist() {
        assertTrue(taskRepository.findAllGrouped().isEmpty());
    }

    @Test
    void findById_shouldReturnTaskForCorrectOwner() {

        Task saved = createTask(
                user, "Task One", TaskStatus.PENDING, TaskPriority.HIGH
        );

        Task result = Objects.requireNonNull(
                taskRepository.findById(user.getId(), saved.getId())
        );

        assertEquals(saved.getId(), result.getId());
    }

    @Test
    void findById_shouldReturnNullForWrongOwner() {

        Task saved = createTask(
                user, "Task One", TaskStatus.PENDING, TaskPriority.HIGH
        );

        assertNull(taskRepository.findById(secondUser.getId(), saved.getId()));
    }

    @Test
    void findByStatus_shouldReturnMatchingTasks() {
        createTask(user, "Pending", TaskStatus.PENDING, TaskPriority.HIGH);
        createTask(user, "Completed", TaskStatus.COMPLETED, TaskPriority.LOW);

        assertEquals(1, taskRepository.findByStatus(TaskStatus.PENDING).size());
    }

    @Test
    void findByPriority_shouldReturnMatchingTasks() {
        createTask(user, "High", TaskStatus.PENDING, TaskPriority.HIGH);
        createTask(user, "Low", TaskStatus.PENDING, TaskPriority.LOW);

        assertEquals(1, taskRepository.findByPriority(TaskPriority.HIGH).size());
    }

    @Test
    void findWithFilters_shouldApplyCombinedCriteria() {
        createTask(user, "Pending High", TaskStatus.PENDING, TaskPriority.HIGH);
        createTask(user, "Pending Low", TaskStatus.PENDING, TaskPriority.LOW);
        createTask(secondUser, "Pending High Other", TaskStatus.PENDING, TaskPriority.HIGH);

        // Test user filter
        assertEquals(2, taskRepository.findByUserId(user.getId()).size());

        // Test user + status
        assertEquals(
                2,
                taskRepository.findByUserIdAndStatus(
                        user.getId(), TaskStatus.PENDING
                ).size()
        );

        // Test user + priority
        assertEquals(
                1,
                taskRepository.findByUserIdAndPriority(
                        user.getId(), TaskPriority.HIGH
                ).size()
        );

        // Test status + priority
        assertEquals(
                2,
                taskRepository.findByStatusAndPriority(
                        TaskStatus.PENDING, TaskPriority.HIGH
                ).size()
        );

        // Test all three filters
        assertEquals(
                1,
                taskRepository.findByUserIdAndStatusAndPriority(
                        user.getId(),
                        TaskStatus.PENDING,
                        TaskPriority.HIGH
                ).size()
        );
    }

    @Test
    void updateOrDelete_shouldModifyOrRemoveExistingTask() {
        Task saved = createTask(
                user, "Old Title", TaskStatus.PENDING, TaskPriority.LOW
        );

        Task updated = new Task(
                saved.getId(),
                "New Title",
                "Updated description",
                user,
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                LocalDate.of(2026, 12, 25)
        );

        // Test update
        Task result = Objects.requireNonNull(
                taskRepository.update(user.getId(), updated)
        );

        assertEquals("New Title", result.getTitle());
        assertEquals(TaskStatus.IN_PROGRESS, result.getStatus());
        assertEquals(TaskPriority.HIGH, result.getPriority());

        // Test delete
        assertTrue(taskRepository.deleteById(user.getId(), saved.getId()));
        assertNull(taskRepository.findById(user.getId(), saved.getId()));
    }

    @Test
    void updateOrDelete_shouldReturnNullOrFalseWhenTaskMissing() {
        Task missing = new Task(
                999,
                "Missing",
                "Description",
                user,
                TaskStatus.PENDING,
                TaskPriority.LOW,
                LocalDate.now()
        );

        assertNull(taskRepository.update(user.getId(), missing));
        
        Task saved = createTask(user, "Task", TaskStatus.PENDING, TaskPriority.HIGH);
        assertFalse(taskRepository.deleteById(secondUser.getId(), saved.getId()));
    }

    @Test
    void existsByUserId_shouldReturnTrueWhenUserHasTasks() {
        createTask(user, "Task", TaskStatus.PENDING, TaskPriority.HIGH);

        assertTrue(taskRepository.existsByUserId(user.getId()));
    }

    @Test
    void existsByUserId_shouldReturnFalseWhenUserHasNoTasks() {
        assertFalse(taskRepository.existsByUserId(secondUser.getId()));
    }

    @Test
    void taskGetUserId_shouldReturnZeroWhenUserIsNull() {

        Task task = new Task(
                0,
                "Task",
                "Description",
                null,
                TaskStatus.PENDING,
                TaskPriority.LOW,
                LocalDate.now()
        );

        assertEquals(0, task.getUserId());
    }
}