package com.example.task_management_api;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TaskManagementApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void userAndTaskLifecycle_shouldWorkCorrectly() throws Exception {

        String userJson = """
                {
                  "name": "Integration User",
                  "email": "integration@example.com",
                  "password": "Harsha@123"
                }
                """;

        String userResponse = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Integration User"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        int userId = com.jayway.jsonpath.JsonPath.read(
                userResponse, "$.id"
        );
        String token = login("integration@example.com");

        String taskJson = """
                {
                  "title": "Integration Task",
                  "description": "Created during integration test",
                  "status": "PENDING",
                  "userId": %d,
                  "priority": "HIGH",
                  "dueDate": "2026-12-20"
                }
                """.formatted(userId);

        String taskResponse = mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .header("Idempotency-Key", java.util.UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Integration Task"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        int taskId = com.jayway.jsonpath.JsonPath.read(
                taskResponse, "$.id"
        );

        mockMvc.perform(get("/api/users/{userId}/tasks/{taskId}",
                        userId, taskId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Integration Task"));

        mockMvc.perform(get("/api/tasks/user/{userId}", userId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Integration Task"));

        mockMvc.perform(get("/api/tasks/status/PENDING")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Integration Task"));

        mockMvc.perform(get("/api/tasks/priority/HIGH")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Integration Task"));

        String updatedTaskJson = """
                {
                  "title": "Updated Integration Task",
                  "description": "Updated description",
                  "status": "IN_PROGRESS",
                  "userId": %d,
                  "priority": "MEDIUM",
                  "dueDate": "2026-12-25"
                }
                """.formatted(userId);

        mockMvc.perform(put("/api/users/{userId}/tasks/{taskId}",
                        userId, taskId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedTaskJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title")
                        .value("Updated Integration Task"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(delete("/api/users/{userId}/tasks/{taskId}",
                        userId, taskId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/users/{userId}/tasks/{taskId}",
                        userId, taskId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());

        mockMvc.perform(delete("/api/users/{id}", userId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    void createDuplicateUser_shouldReturnConflict() throws Exception {

        String userJson = """
                {
                  "name": "Integration User",
                  "email": "duplicate@example.com",
                  "password": "Harsha@123"
                }
                """;

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("Email already exists"));
    }

    @Test
    void deleteUserWithAssignedTasks_shouldReturnConflict() throws Exception {

        String userJson = """
                {
                  "name": "Task Owner",
                  "email": "owner@example.com",
                  "password": "Harsha@123"
                }
                """;

        String userResponse = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userJson))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        int userId = com.jayway.jsonpath.JsonPath.read(
                userResponse, "$.id"
        );
        String token = login("owner@example.com");

        String taskJson = """
                {
                  "title": "Assigned Task",
                  "description": "Task prevents user deletion",
                  "status": "PENDING",
                  "userId": %d,
                  "priority": "HIGH",
                  "dueDate": "2026-12-20"
                }
                """.formatted(userId);

        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .header("Idempotency-Key", java.util.UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/users/{id}", userId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value(
                        "Cannot delete user because tasks are assigned to them"
                ));

        mockMvc.perform(get("/api/users/{id}", userId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    private String login(String username) throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"Harsha@123"}
                                """.formatted(username)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(response, "$.accessToken");
    }
}
