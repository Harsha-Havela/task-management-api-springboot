package com.example.task_management_api.controller;

import com.example.task_management_api.dto.TaskResponseDTO;
import com.example.task_management_api.exception.GlobalExceptionHandler;
import com.example.task_management_api.mapper.TaskMapper;
import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.model.TaskStatus;
import com.example.task_management_api.model.User;
import com.example.task_management_api.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private TaskMapper taskMapper;

    private Task createTask() {
        User user = new User(1, "Harsha", "harsha@example.com", "hash");

        return new Task(
                1,
                "Test Task",
                "Task description",
                user,
                TaskStatus.PENDING,
                TaskPriority.HIGH,
                LocalDate.of(2026, 12, 20)
        );
    }

    private TaskResponseDTO createResponse() {
        return new TaskResponseDTO(
                1,
                "Test Task",
                "Task description",
                TaskStatus.PENDING,
                1,
                TaskPriority.HIGH,
                LocalDate.of(2026, 12, 20)
        );
    }

    private String validTaskJson() {
        return """
                {
                  "title": "Test Task",
                  "description": "Task description",
                  "status": "PENDING",
                  "userId": 1,
                  "priority": "HIGH",
                  "dueDate": "2026-12-20"
                }
                """;
    }

    @Test
    void createTask_shouldReturnCreatedTask() throws Exception {

        Task task = createTask();

        when(taskMapper.toEntity(any())).thenReturn(task);
        when(taskService.createTask(any(Task.class), eq(1))).thenReturn(task);
        when(taskMapper.toResponseDTO(task)).thenReturn(createResponse());

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validTaskJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Test Task"));
    }

    @Test
    void createTask_shouldReturnBadRequestForMissingFields() throws Exception {

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "userId": 1
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTask_shouldReturnBadRequestForInvalidStatus() throws Exception {

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Test",
                                  "description": "Description",
                                  "status": "WRONG_STATUS",
                                  "userId": 1,
                                  "priority": "HIGH",
                                  "dueDate": "2026-12-20"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value(
                        "Invalid task status. Allowed values are: PENDING, IN_PROGRESS, COMPLETED"
                ));
    }

    @Test
    void createTask_shouldReturnBadRequestForInvalidDate() throws Exception {

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Test",
                                  "description": "Description",
                                  "status": "PENDING",
                                  "userId": 1,
                                  "priority": "HIGH",
                                  "dueDate": "not-a-date"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value("Invalid request body or field value"));
    }

    @Test
    void getAllTasks_shouldReturnGroupedTasks() throws Exception {

        Task task = createTask();

        Map<Long, Map<Long, Task>> grouped = new HashMap<>();
        Map<Long, Task> userTasks = new HashMap<>();

        userTasks.put(1L, task);
        grouped.put(1L, userTasks);

        when(taskService.getAllTasks()).thenReturn(grouped);
        when(taskMapper.toResponseDTO(task)).thenReturn(createResponse());

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.1.1.title").value("Test Task"));
    }

    @Test
    void getAllTasks_shouldReturnEmptyMap() throws Exception {

        when(taskService.getAllTasks()).thenReturn(new HashMap<>());

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(content().json("{}"));
    }

    @Test
    void getTaskById_shouldReturnTask() throws Exception {

        Task task = createTask();

        when(taskService.getTaskById(1, 1)).thenReturn(task);
        when(taskMapper.toResponseDTO(task)).thenReturn(createResponse());

        mockMvc.perform(get("/api/users/1/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test Task"));
    }

    @Test
    void getTaskById_shouldReturnNotFound() throws Exception {

        when(taskService.getTaskById(1, 99))
                .thenThrow(new com.example.task_management_api.exception.ResourceNotFoundException(
                        "Task not found"
                ));

        mockMvc.perform(get("/api/users/1/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Task not found"));
    }

    @Test
    void getTasksByStatus_shouldReturnMatchingTasks() throws Exception {

        Task task = createTask();

        when(taskService.getTasksByStatus(TaskStatus.PENDING))
                .thenReturn(List.of(task));
        when(taskMapper.toResponseDTO(task)).thenReturn(createResponse());

        mockMvc.perform(get("/api/tasks/status/PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void getTasksByPriority_shouldReturnMatchingTasks() throws Exception {

        Task task = createTask();

        when(taskService.getTasksByPriority(TaskPriority.HIGH))
                .thenReturn(List.of(task));
        when(taskMapper.toResponseDTO(task)).thenReturn(createResponse());

        mockMvc.perform(get("/api/tasks/priority/HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].priority").value("HIGH"));
    }

    @Test
    void getTasksByUserWithFilters_shouldReturnFilteredTasks() throws Exception {

        Task task = createTask();

        when(taskService.getTasksByUserId(1)).thenReturn(List.of(task));
        when(taskService.getTasksByUserIdAndStatus(1, TaskStatus.PENDING))
                .thenReturn(List.of(task));
        when(taskService.getTasksByUserIdAndPriority(1, TaskPriority.HIGH))
                .thenReturn(List.of(task));
        when(taskMapper.toResponseDTO(task)).thenReturn(createResponse());

        // Test by user
        mockMvc.perform(get("/api/tasks/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value(1));

        // Test by user and status
        mockMvc.perform(get("/api/tasks/user/1/status/PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].status").value("PENDING"));

        // Test by user and priority
        mockMvc.perform(get("/api/tasks/user/1/priority/HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].priority").value("HIGH"));
    }

    @Test
    void getTasksByStatusAndPriority_shouldReturnFilteredTasks() throws Exception {

        Task task = createTask();

        when(taskService.getTasksByStatusAndPriority(
                TaskStatus.PENDING, TaskPriority.HIGH
        )).thenReturn(List.of(task));

        when(taskMapper.toResponseDTO(task)).thenReturn(createResponse());

        mockMvc.perform(get("/api/tasks/status/PENDING/priority/HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Task"));
    }

    @Test
    void getTasksByUserIdAndStatusAndPriority_shouldReturnFilteredTasks()
            throws Exception {

        Task task = createTask();

        when(taskService.getTasksByUserIdAndStatusAndPriority(
                1, TaskStatus.PENDING, TaskPriority.HIGH
        )).thenReturn(List.of(task));

        when(taskMapper.toResponseDTO(task)).thenReturn(createResponse());

        mockMvc.perform(get(
                        "/api/tasks/user/1/status/PENDING/priority/HIGH"
                ))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Test Task"));
    }

    @Test
    void updateTask_shouldReturnUpdatedTask() throws Exception {

        Task task = createTask();

        when(taskMapper.toEntity(any())).thenReturn(task);
        when(taskService.updateTask(eq(1), any(Task.class), eq(1)))
                .thenReturn(task);
        when(taskMapper.toResponseDTO(task)).thenReturn(createResponse());

        mockMvc.perform(put("/api/users/1/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validTaskJson()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void updateTask_shouldReturnBadRequestForInvalidInput() throws Exception {

        mockMvc.perform(put("/api/users/1/tasks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "userId": 1
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteTask_shouldReturnNoContent() throws Exception {

        doNothing().when(taskService).deleteTask(1, 1);

        mockMvc.perform(delete("/api/users/1/tasks/1"))
                .andExpect(status().isNoContent());

        verify(taskService).deleteTask(1, 1);
    }
}