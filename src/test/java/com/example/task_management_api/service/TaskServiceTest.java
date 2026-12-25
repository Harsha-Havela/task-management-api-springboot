
package com.example.task_management_api.service;

import com.example.task_management_api.exception.ResourceNotFoundException;
import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.model.TaskStatus;
import com.example.task_management_api.model.User;
import com.example.task_management_api.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private TaskService taskService;

    private User user;
    private User anotherUser;
    private Task task;

    @BeforeEach
    void setUp() {
        user = new User(
                1,
                "Harsha",
                "harsha@example.com",
                "hashedPassword"
        );

        anotherUser = new User(
                2,
                "John",
                "john@example.com",
                "hashedPassword"
        );

        task = new Task(
                1,
                "Complete API",
                "Finish backend API",
                user,
                TaskStatus.PENDING,
                TaskPriority.MEDIUM,
                LocalDate.of(2026, 12, 15)
        );
    }

    @Test
    void shouldCreateTask_whenUserExists() {
        when(userService.getUserById(1)).thenReturn(user);
        when(taskRepository.save(task)).thenReturn(task);

        Task result = taskService.createTask(task, 1);

        assertNotNull(result);
        assertEquals("Complete API", result.getTitle());
        assertEquals(1, result.getUserId());

        verify(userService).getUserById(1);
        verify(taskRepository).save(task);
    }

    @Test
    void shouldNotSaveTask_whenUserDoesNotExist() {
        when(userService.getUserById(99))
                .thenThrow(new ResourceNotFoundException("User not found"));

        Task newTask = new Task(
                0,
                "New Task",
                "Description",
                null,
                TaskStatus.PENDING,
                TaskPriority.LOW,
                LocalDate.of(2026, 12, 15)
        );

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.createTask(newTask, 99)
        );

        assertEquals("User not found", exception.getMessage());
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void shouldReturnAllTasksGroupedByUser_whenTasksExist() {
        Map<Long, Map<Long, Task>> groupedTasks = Map.of(
                1L, Map.of(1L, task)
        );

        when(taskRepository.findAllGrouped()).thenReturn(groupedTasks);

        Map<Long, Map<Long, Task>> result = taskService.getAllTasks();

        assertEquals(1, result.size());
        assertTrue(result.containsKey(1L));
        assertEquals("Complete API", result.get(1L).get(1L).getTitle());
    }

    @Test
    void shouldReturnTask_whenTaskBelongsToUser() {
        when(userService.getUserById(1)).thenReturn(user);
        when(taskRepository.findById(1, 1)).thenReturn(task);

        Task result = taskService.getTaskById(1, 1);

        assertEquals(1, result.getId());
        assertEquals("Complete API", result.getTitle());
    }

    @Test
    void shouldThrowException_whenTaskDoesNotExist() {
        when(userService.getUserById(1)).thenReturn(user);
        when(taskRepository.findById(1, 99)).thenReturn(null);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.getTaskById(1, 99)
        );

        assertEquals("Task not found", exception.getMessage());
    }

    @Test
    void shouldReturnTasksByStatus_whenStatusMatches() {
        when(taskRepository.findByStatus(TaskStatus.PENDING))
                .thenReturn(List.of(task));

        List<Task> result = taskService.getTasksByStatus(TaskStatus.PENDING);

        assertEquals(1, result.size());
        assertEquals(TaskStatus.PENDING, result.get(0).getStatus());
    }

    @Test
    void shouldReturnTasksByPriority_whenPriorityMatches() {
        when(taskRepository.findByPriority(TaskPriority.MEDIUM))
                .thenReturn(List.of(task));

        List<Task> result = taskService.getTasksByPriority(TaskPriority.MEDIUM);

        assertEquals(1, result.size());
        assertEquals(TaskPriority.MEDIUM, result.get(0).getPriority());
    }

    @Test
    void shouldReturnUserTasks_whenUserExists() {
        when(userService.getUserById(1)).thenReturn(user);
        when(taskRepository.findByUserId(1)).thenReturn(List.of(task));

        List<Task> result = taskService.getTasksByUserId(1);

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getUserId());
    }

    @Test
    void shouldThrowException_whenSearchingTasksForMissingUser() {
        when(userService.getUserById(99))
                .thenThrow(new ResourceNotFoundException("User not found"));

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.getTasksByUserId(99)
        );

        assertEquals("User not found", exception.getMessage());
    }

    @Test
    void shouldReturnUserTasksByStatus_whenUserAndStatusMatch() {
        when(userService.getUserById(1)).thenReturn(user);
        when(taskRepository.findByUserIdAndStatus(1, TaskStatus.PENDING))
                .thenReturn(List.of(task));

        List<Task> result = taskService.getTasksByUserIdAndStatus(1, TaskStatus.PENDING);

        assertEquals(1, result.size());
        assertEquals(TaskStatus.PENDING, result.get(0).getStatus());
    }

    @Test
    void shouldReturnUserTasksByPriority_whenUserAndPriorityMatch() {
        when(userService.getUserById(1)).thenReturn(user);
        when(taskRepository.findByUserIdAndPriority(1, TaskPriority.MEDIUM))
                .thenReturn(List.of(task));

        List<Task> result = taskService.getTasksByUserIdAndPriority(1, TaskPriority.MEDIUM);

        assertEquals(1, result.size());
        assertEquals(TaskPriority.MEDIUM, result.get(0).getPriority());
    }

    @Test
    void shouldReturnTasksByMultipleFilters_whenCriteriaMatch() {
        when(taskRepository.findByStatusAndPriority(
                TaskStatus.PENDING, TaskPriority.MEDIUM
        )).thenReturn(List.of(task));
        when(userService.getUserById(1)).thenReturn(user);
        when(taskRepository.findByUserIdAndStatusAndPriority(
                1, TaskStatus.PENDING, TaskPriority.MEDIUM
        )).thenReturn(List.of(task));

        // Test status and priority filter
        List<Task> byStatusAndPriority = taskService.getTasksByStatusAndPriority(
                TaskStatus.PENDING, TaskPriority.MEDIUM
        );
        assertEquals(1, byStatusAndPriority.size());
        assertEquals(TaskStatus.PENDING, byStatusAndPriority.get(0).getStatus());
        assertEquals(TaskPriority.MEDIUM, byStatusAndPriority.get(0).getPriority());

        // Test all three filters (user, status, priority)
        List<Task> byAll = taskService.getTasksByUserIdAndStatusAndPriority(
                1, TaskStatus.PENDING, TaskPriority.MEDIUM
        );
        assertEquals(1, byAll.size());
        assertEquals(1, byAll.get(0).getUserId());
        assertEquals(TaskStatus.PENDING, byAll.get(0).getStatus());
        assertEquals(TaskPriority.MEDIUM, byAll.get(0).getPriority());
    }

    @Test
    void shouldUpdateTask_whenTaskExistsAndOwnershipIsUnchanged() {
        Task updatedTask = new Task(
                1,
                "Updated title",
                "Updated description",
                user,
                TaskStatus.IN_PROGRESS,
                TaskPriority.HIGH,
                LocalDate.of(2026, 12, 20)
        );

        when(taskRepository.findById(1, 1)).thenReturn(task);
        when(taskRepository.update(1, updatedTask)).thenReturn(updatedTask);

        Task result = Objects.requireNonNull(
                taskService.updateTask(1, updatedTask, 1)
        );

        assertEquals("Updated title", result.getTitle());
        verify(taskRepository).update(1, updatedTask);
    }

    @Test
void shouldThrowException_whenRepositoryUpdateReturnsNull() {
    Task updatedTask = new Task(
            1,
            "Updated title",
            "Updated description",
            user,
            TaskStatus.IN_PROGRESS,
            TaskPriority.HIGH,
            LocalDate.of(2026, 12, 20)
    );

    when(taskRepository.findById(1, 1)).thenReturn(task);
    when(taskRepository.update(1, updatedTask)).thenReturn(null);

    ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> taskService.updateTask(1, updatedTask, 1)
    );

    assertEquals("Task not found", exception.getMessage());

    verify(taskRepository).update(1, updatedTask);
}

    @Test
    void shouldDeleteTask_whenTaskExists() {
        when(userService.getUserById(1)).thenReturn(user);
        when(taskRepository.findById(1, 1)).thenReturn(task);

        assertDoesNotThrow(() -> taskService.deleteTask(1, 1));

        verify(taskRepository).deleteById(1, 1);
    }

    @Test
    void shouldThrowException_whenUpdatingMissingTask() {
        Task updatedTask = new Task(
                99,
                "Updated title",
                "Description",
                user,
                TaskStatus.PENDING,
                TaskPriority.MEDIUM,
                LocalDate.of(2026, 12, 20)
        );

        when(taskRepository.findById(1, 99)).thenReturn(null);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.updateTask(1, updatedTask, 1)
        );

        assertEquals("Task not found", exception.getMessage());
        verify(taskRepository, never()).update(anyInt(), any(Task.class));
    }

    @Test
    void shouldThrowException_whenDeletingMissingTask() {
        when(userService.getUserById(1)).thenReturn(user);
        when(taskRepository.findById(1, 99)).thenReturn(null);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.deleteTask(1, 99)
        );

        assertEquals("Task not found", exception.getMessage());
        verify(taskRepository, never()).deleteById(anyInt(), anyInt());
    }

    @Test
    void shouldRejectOwnershipChange_whenRequestedUserDiffersFromOwner() {
        Task updatedTask = new Task(
                1,
                "Updated title",
                "Description",
                anotherUser,
                TaskStatus.PENDING,
                TaskPriority.MEDIUM,
                LocalDate.of(2026, 12, 20)
        );

        when(taskRepository.findById(1, 1)).thenReturn(task);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> taskService.updateTask(1, updatedTask, 2)
        );

        assertEquals("Cannot change task ownership", exception.getMessage());
        verify(taskRepository, never()).update(anyInt(), any(Task.class));
    }

    @Test
    void shouldReturnTrue_whenUserHasTasks() {
        when(taskRepository.existsByUserId(1)).thenReturn(true);

        assertTrue(taskService.hasTasksForUser(1));
    }

    @Test
    void shouldReturnFalse_whenUserHasNoTasks() {
        when(taskRepository.existsByUserId(2)).thenReturn(false);

        assertFalse(taskService.hasTasksForUser(2));
    }
}
