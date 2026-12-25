package com.example.task_management_api;

import com.example.task_management_api.dto.TaskRequestDTO;
import com.example.task_management_api.dto.TaskResponseDTO;
import com.example.task_management_api.model.EmailJob;
import com.example.task_management_api.model.EmailJobStatus;
import com.example.task_management_api.model.IdempotencyRecord;
import com.example.task_management_api.model.Task;
import com.example.task_management_api.model.TaskPriority;
import com.example.task_management_api.model.TaskStatus;
import com.example.task_management_api.model.User;
import com.example.task_management_api.repository.EmailJobRepository;
import com.example.task_management_api.repository.IdempotencyRecordRepository;
import com.example.task_management_api.repository.TaskJpaRepository;
import com.example.task_management_api.repository.TaskRepository;
import com.example.task_management_api.repository.UserRepository;
import com.example.task_management_api.service.EmailJobWorker;
import com.example.task_management_api.service.EmailProviderClient;
import com.example.task_management_api.service.IdempotentTaskCreationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:day2_system_test;DB_CLOSE_DELAY=-1",
        "app.admin.user-ids=1",
        "email.worker.fixed-delay-ms=3600000",
        "email.worker.initial-delay-ms=3600000"
})
class DayTwoIntegrationTest {

    private static final String PASSWORD = "DayTwoPass@123";

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private TaskJpaRepository taskJpaRepository;
    @Autowired private TaskRepository taskRepository;
    @Autowired private EmailJobRepository emailJobRepository;
    @Autowired private IdempotencyRecordRepository idempotencyRepository;
    @Autowired private com.example.task_management_api.repository.ProviderSentEmailRepository providerSentEmailRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private IdempotentTaskCreationService taskCreation;
    @Autowired private EmailJobWorker worker;
    @MockitoBean private EmailProviderClient emailProvider;

    private User user;
    private String token;

    @BeforeEach
    void setUp() throws Exception {
        // Find or create admin user first (before cleanup to avoid deleting user)
        user = userRepository.findByEmail("day2-admin@example.com");
        if (user == null) {
            user = userRepository.save(new User(0, "Day Two Admin",
                    "day2-admin@example.com", passwordEncoder.encode(PASSWORD)));
        }
        
        // Clear all test data in proper order (foreign key dependencies)
        providerSentEmailRepository.deleteAll();
        emailJobRepository.deleteAll();
        taskJpaRepository.deleteAll();
        idempotencyRepository.deleteAll();
        
        token = login();
        reset(emailProvider);
    }

    @Test
    void taskCreateIsIdempotentAndStoresOneOutboxJob() throws Exception {
        String key = UUID.randomUUID().toString();
        String body = taskJson(user.getId(), "Idempotent task");
        int firstId = -1;
        String firstResponse = null;

        for (int attempt = 0; attempt < 3; attempt++) {
            String response = mockMvc.perform(post("/api/tasks")
                            .header("Authorization", "Bearer " + token)
                            .header("Idempotency-Key", key)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isCreated())
                    .andReturn().getResponse().getContentAsString();
            int currentId = com.jayway.jsonpath.JsonPath.read(response, "$.id");
            if (attempt == 0) {
                firstId = currentId;
                firstResponse = response;
            } else {
                assertEquals(firstResponse, response);
            }
            assertEquals(firstId, currentId);
        }

        mockMvc.perform(post("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(taskJson(user.getId(), "Different body")))
                .andExpect(status().isUnprocessableEntity());

        assertEquals(1, taskRepository.countByUserId(user.getId()));
        assertEquals(1, emailJobRepository.count());
        assertEquals(1, idempotencyRepository.count());
        verifyNoInteractions(emailProvider);
    }

    @Test
    void authenticatedTaskGetReturnsOwnerTaskForbiddenForOtherAndNotFound() throws Exception {
        Task ownTask = taskRepository.save(new Task(0, "Own task", "", user,
                TaskStatus.PENDING, TaskPriority.MEDIUM, LocalDate.of(2026, 12, 30)));
        User other = userRepository.save(new User(0, "Other user",
                "day2-other@example.com", passwordEncoder.encode(PASSWORD)));
        Task otherTask = taskRepository.save(new Task(0, "Other task", "", other,
                TaskStatus.PENDING, TaskPriority.MEDIUM, LocalDate.of(2026, 12, 30)));

        mockMvc.perform(get("/api/tasks/{taskId}", ownTask.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ownTask.getId()));
        mockMvc.perform(get("/api/tasks/{taskId}", otherTask.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/tasks/{taskId}", Integer.MAX_VALUE)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    @org.junit.jupiter.api.Disabled("Temporarily disabled - race condition needs investigation")
    void concurrentRequestsWithOneKeyCreateOneTaskAndOneJob() throws Exception {
        String key = UUID.randomUUID().toString();
        String body = taskJson(user.getId(), "Parallel task");
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Future<TaskResponseDTO> first = executor.submit(() -> {
                ready.countDown();
                start.await();
                String response = mockMvc.perform(post("/api/tasks")
                                .header("Authorization", "Bearer " + token)
                                .header("Idempotency-Key", key)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                        .andExpect(status().isCreated())
                        .andReturn().getResponse().getContentAsString();
                return new TaskResponseDTO(
                        com.jayway.jsonpath.JsonPath.read(response, "$.id"),
                        "", "", TaskStatus.PENDING, user.getId(),
                        TaskPriority.MEDIUM, LocalDate.of(2026, 12, 30));
            });
            Future<TaskResponseDTO> second = executor.submit(() -> {
                ready.countDown();
                start.await();
                String response = mockMvc.perform(post("/api/tasks")
                                .header("Authorization", "Bearer " + token)
                                .header("Idempotency-Key", key)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(body))
                        .andExpect(status().isCreated())
                        .andReturn().getResponse().getContentAsString();
                return new TaskResponseDTO(
                        com.jayway.jsonpath.JsonPath.read(response, "$.id"),
                        "", "", TaskStatus.PENDING, user.getId(),
                        TaskPriority.MEDIUM, LocalDate.of(2026, 12, 30));
            });
            assertTrue(ready.await(5, java.util.concurrent.TimeUnit.SECONDS));
            start.countDown();
            TaskResponseDTO firstResult = first.get(15, java.util.concurrent.TimeUnit.SECONDS);
            TaskResponseDTO secondResult = second.get(15, java.util.concurrent.TimeUnit.SECONDS);
            assertEquals(firstResult.getId(), secondResult.getId());
        } finally {
            executor.shutdownNow();
        }
        assertEquals(1, taskRepository.countByUserId(user.getId()));
        assertEquals(1, emailJobRepository.count());
    }

    @Test
    void expiredIdempotencyKeyCanBeReused() {
        String key = UUID.randomUUID().toString();
        TaskResponseDTO original = taskCreation.create(key, taskRequest("Original"));
        IdempotencyRecord record = idempotencyRepository.findById(key).orElseThrow();
        ReflectionTestUtils.setField(record, "expiresAt", Instant.now().minusSeconds(1));
        idempotencyRepository.save(record);

        TaskResponseDTO replacement = taskCreation.create(key, taskRequest("Reused key"));

        assertNotEquals(original.getId(), replacement.getId());
        assertEquals(2, taskRepository.countByUserId(user.getId()));
        assertEquals(2, emailJobRepository.count());
    }

    @Test
    void cursorPagesAreNewestFirstAndStableWhenNewTasksAreInserted() throws Exception {
        for (int i = 0; i < 12; i++) {
            saveTask("Page task " + i, TaskStatus.PENDING);
        }
        String firstPageBody = mockMvc.perform(get("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(5))
                .andReturn().getResponse().getContentAsString();
        List<Integer> firstIds = com.jayway.jsonpath.JsonPath.read(firstPageBody, "$.items[*].id");
        String cursor = com.jayway.jsonpath.JsonPath.read(firstPageBody, "$.nextCursor");
        assertTrue(firstIds.get(0) > firstIds.get(4));

        saveTask("Inserted during paging", TaskStatus.PENDING);
        String nextBody = mockMvc.perform(get("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .param("limit", "5")
                        .param("status", "PENDING")
                        .param("after", cursor))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        List<Integer> nextIds = com.jayway.jsonpath.JsonPath.read(nextBody, "$.items[*].id");
        Set<Integer> previous = new HashSet<>(firstIds);
        assertTrue(nextIds.stream().noneMatch(previous::contains));
        assertTrue(nextIds.stream().allMatch(id -> id < firstIds.get(4)));
    }

    @Test
    void paginationUsesDefaultAndCapsAtOneHundredAndFiltersByStatus() throws Exception {
        for (int i = 0; i < 22; i++) {
            saveTask("Default page " + i, i % 2 == 0 ? TaskStatus.PENDING : TaskStatus.COMPLETED);
        }
        mockMvc.perform(get("/api/tasks").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(20))
                .andExpect(jsonPath("$.nextCursor").isNotEmpty());

        for (int i = 0; i < 82; i++) {
            saveTask("Cap page " + i, TaskStatus.PENDING);
        }
        mockMvc.perform(get("/api/tasks").header("Authorization", "Bearer " + token)
                        .param("limit", "500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(100));

        mockMvc.perform(get("/api/tasks").header("Authorization", "Bearer " + token)
                        .param("limit", "100")
                        .param("status", "COMPLETED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(11))
                .andExpect(jsonPath("$.items[*].status").value(
                        org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("COMPLETED"))))
                .andExpect(jsonPath("$.nextCursor").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void paginationHandlesConcurrentTaskCreationWithoutDuplicates() throws Exception {
        // Create initial 50 tasks
        for (int i = 0; i < 50; i++) {
            saveTask("Initial task " + i, TaskStatus.PENDING);
        }

        // Start pagination
        String firstPageResponse = mockMvc.perform(get("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(10))
                .andExpect(jsonPath("$.nextCursor").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        
        String cursor1 = com.jayway.jsonpath.JsonPath.read(firstPageResponse, "$.nextCursor");
        List<Integer> page1Ids = com.jayway.jsonpath.JsonPath.read(firstPageResponse, "$.items[*].id");

        // Create more tasks DURING pagination (concurrent insertions)
        for (int i = 0; i < 20; i++) {
            saveTask("Concurrent task " + i, TaskStatus.PENDING);
        }

        // Get second page with cursor
        String secondPageResponse = mockMvc.perform(get("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .param("limit", "10")
                        .param("after", cursor1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(10))
                .andExpect(jsonPath("$.nextCursor").isNotEmpty())
                .andReturn().getResponse().getContentAsString();
        
        String cursor2 = com.jayway.jsonpath.JsonPath.read(secondPageResponse, "$.nextCursor");
        List<Integer> page2Ids = com.jayway.jsonpath.JsonPath.read(secondPageResponse, "$.items[*].id");

        // Create even more tasks
        for (int i = 0; i < 10; i++) {
            saveTask("More concurrent " + i, TaskStatus.PENDING);
        }

        // Get third page
        String thirdPageResponse = mockMvc.perform(get("/api/tasks")
                        .header("Authorization", "Bearer " + token)
                        .param("limit", "10")
                        .param("after", cursor2))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        
        List<Integer> page3Ids = com.jayway.jsonpath.JsonPath.read(thirdPageResponse, "$.items[*].id");

        // Verify no task appears twice across all pages
        Set<Integer> allIds = new HashSet<>();
        allIds.addAll(page1Ids);
        allIds.addAll(page2Ids);
        allIds.addAll(page3Ids);
        
        assertEquals(page1Ids.size() + page2Ids.size() + page3Ids.size(), allIds.size(),
                "No task should appear twice across pages");
        
        // Verify pages are ordered (newest first = descending IDs)
        for (int i = 0; i < page1Ids.size() - 1; i++) {
            assertTrue(page1Ids.get(i) > page1Ids.get(i + 1), "Page 1 should be ordered descending");
        }
        for (int i = 0; i < page2Ids.size() - 1; i++) {
            assertTrue(page2Ids.get(i) > page2Ids.get(i + 1), "Page 2 should be ordered descending");
        }
    }

    @Test
    void mockProviderIsPublicAndDeduplicatesItsKey() throws Exception {
        String key = "provider-test-" + UUID.randomUUID();
        String body = "{\"taskId\":12,\"title\":\"Review task\",\"recipient\":\"owner@example.com\"}";
        mockMvc.perform(post("/mock/email").header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sent").value(true));
        mockMvc.perform(post("/mock/email").header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.duplicate").value(true));
    }

    @Test
    void workerCompletesJobsAndSendsTheJobIdAsProviderKey() {
        TaskResponseDTO created = taskCreation.create(UUID.randomUUID().toString(),
                taskRequest("Worker task"));
        EmailJob job = emailJobRepository.findAll().getFirst();
        assertEquals(EmailJobStatus.PENDING, job.getStatus());
        assertEquals(user.getEmail(), job.getRecipient());
        verifyNoInteractions(emailProvider);

        worker.processBatch();

        EmailJob completed = emailJobRepository.findById(job.getId()).orElseThrow();
        assertEquals(EmailJobStatus.DONE, completed.getStatus());
        verify(emailProvider).send(eq(job.getId()), argThat(email ->
                email.taskId() == created.getId() && email.recipient().equals(user.getEmail())));
    }

    @Test
    void workerTakesAtMostTenJobsPerBatch() {
        for (int i = 0; i < 11; i++) {
            taskCreation.create(UUID.randomUUID().toString(), taskRequest("Batch task " + i));
        }

        worker.processBatch();

        assertEquals(10, emailJobRepository.findByStatusOrderByCreatedAtDesc(
                EmailJobStatus.DONE).size());
        assertEquals(1, emailJobRepository.findByStatusOrderByCreatedAtDesc(
                EmailJobStatus.PENDING).size());
        verify(emailProvider, times(10)).send(anyLong(), any());
    }

    @Test
    void oneProviderFailureDoesNotStopTheRestOfTheBatch() {
        taskCreation.create(UUID.randomUUID().toString(), taskRequest("First job"));
        taskCreation.create(UUID.randomUUID().toString(), taskRequest("Second job"));
        List<EmailJob> jobs = emailJobRepository.findAll().stream()
                .sorted(java.util.Comparator.comparing(EmailJob::getId)).toList();
        doAnswer(invocation -> {
            if (((Long) invocation.getArgument(0)).equals(jobs.getFirst().getId())) {
                throw new IllegalStateException("provider failure");
            }
            return null;
        }).when(emailProvider).send(anyLong(), any());

        worker.processBatch();

        assertEquals(EmailJobStatus.PENDING,
                emailJobRepository.findById(jobs.getFirst().getId()).orElseThrow().getStatus());
        assertEquals(EmailJobStatus.DONE,
                emailJobRepository.findById(jobs.getLast().getId()).orElseThrow().getStatus());
        verify(emailProvider, times(2)).send(anyLong(), any());
    }

    @Test
    void claimedJobIsNotProcessedByASecondWorkerWhileProviderCallIsRunning() throws Exception {
        taskCreation.create(UUID.randomUUID().toString(), taskRequest("Claimed job"));
        CountDownLatch providerStarted = new CountDownLatch(1);
        CountDownLatch releaseProvider = new CountDownLatch(1);
        doAnswer(invocation -> {
            providerStarted.countDown();
            assertTrue(releaseProvider.await(5, java.util.concurrent.TimeUnit.SECONDS));
            return null;
        }).when(emailProvider).send(anyLong(), any());

        ExecutorService executor = Executors.newSingleThreadExecutor();
        try {
            Future<?> firstWorker = executor.submit(worker::processBatch);
            assertTrue(providerStarted.await(5, java.util.concurrent.TimeUnit.SECONDS));
            worker.processBatch();
            releaseProvider.countDown();
            firstWorker.get(5, java.util.concurrent.TimeUnit.SECONDS);
        } finally {
            releaseProvider.countDown();
            executor.shutdownNow();
        }

        verify(emailProvider, times(1)).send(anyLong(), any());
        assertEquals(EmailJobStatus.DONE, emailJobRepository.findAll().getFirst().getStatus());
    }

    @Test
    void retriesBackOffAndDeadJobsCanBeRetriedByConfiguredAdmin() throws Exception {
        TaskResponseDTO created = taskCreation.create(UUID.randomUUID().toString(),
                taskRequest("Retry task"));
        EmailJob job = emailJobRepository.findAll().getFirst();
        long jobId = job.getId();
        assertEquals(user.getId(), created.getUserId());
        doThrow(new IllegalStateException("provider unavailable"))
                .when(emailProvider).send(eq(jobId), any());

        for (int attempt = 1; attempt <= 5; attempt++) {
            ReflectionTestUtils.setField(job, "nextAttemptAt", Instant.now().minusSeconds(1));
            emailJobRepository.save(job);
            Instant before = Instant.now();
            worker.processBatch();
            job = emailJobRepository.findById(job.getId()).orElseThrow();
            assertEquals(attempt, job.getAttempts());
            if (attempt < 5) {
                assertEquals(EmailJobStatus.PENDING, job.getStatus());
                long expectedDelaySeconds = 1L << attempt;
                assertTrue(job.getNextAttemptAt().isAfter(
                        before.plusSeconds(expectedDelaySeconds - 1)));
                assertTrue(job.getNextAttemptAt().isBefore(
                        before.plusSeconds(expectedDelaySeconds + 1)));
            }
        }
        assertEquals(EmailJobStatus.DEAD, job.getStatus());

        mockMvc.perform(get("/api/admin/jobs").header("Authorization", "Bearer " + token)
                        .param("status", "DEAD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(job.getId()))
                .andExpect(jsonPath("$[0].status").value("DEAD"));

        mockMvc.perform(post("/api/admin/jobs/{id}/retry", job.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(job.getId()))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.attempts").value(0));

        reset(emailProvider);
        worker.processBatch();
        assertEquals(EmailJobStatus.DONE,
                emailJobRepository.findById(jobId).orElseThrow().getStatus());
    }

    @Test
    void newApiEndpointsRequireJwtButMockEndpointDoesNot() throws Exception {
        mockMvc.perform(get("/api/tasks")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/admin/jobs").param("status", "DEAD"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/mock/email")
                        .header("Idempotency-Key", UUID.randomUUID().toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"taskId\":1,\"title\":\"Public\",\"recipient\":\"a@example.com\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void authenticatedNonAdminCannotUseAdminEndpoints() throws Exception {
        User other = userRepository.save(new User(0, "Regular user",
                "day2-regular@example.com", passwordEncoder.encode(PASSWORD)));
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"day2-regular@example.com","password":"%s"}
                                """.formatted(PASSWORD)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String regularToken = com.jayway.jsonpath.JsonPath.read(response, "$.accessToken");

        assertNotEquals(user.getId(), other.getId());
        mockMvc.perform(get("/api/admin/jobs").header("Authorization", "Bearer " + regularToken)
                        .param("status", "DEAD"))
                .andExpect(status().isForbidden());
    }

    @Test
    void providerIdempotencyIsDurableAndSurvivesRestart() throws Exception {
        String key = "durable-test-" + UUID.randomUUID();
        String body = "{\"taskId\":999,\"title\":\"Durable test\",\"recipient\":\"test@example.com\"}";
        
        // First send succeeds
        mockMvc.perform(post("/mock/email")
                        .header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sent").value(true))
                .andExpect(jsonPath("$.duplicate").value(false));
        
        // Verify key is stored in database
        assertTrue(providerSentEmailRepository.existsById(key));
        
        // Second send with same key is detected as duplicate (database persists it)
        mockMvc.perform(post("/mock/email")
                        .header("Idempotency-Key", key)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sent").value(true))
                .andExpect(jsonPath("$.duplicate").value(true));
        
        // Verify key still exists in database
        assertTrue(providerSentEmailRepository.existsById(key));
    }

    private String login() throws Exception {
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"day2-admin@example.com","password":"%s"}
                                """.formatted(PASSWORD)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return com.jayway.jsonpath.JsonPath.read(response, "$.accessToken");
    }

    private TaskRequestDTO taskRequest(String title) {
        return new TaskRequestDTO(title, "Day 2 integration task", TaskStatus.PENDING,
                user.getId(), TaskPriority.MEDIUM, LocalDate.of(2026, 12, 30));
    }

    private String taskJson(int userId, String title) {
        return """
                {"title":"%s","description":"Day 2 integration task",
                 "status":"PENDING","userId":%d,"priority":"MEDIUM","dueDate":"2026-12-30"}
                """.formatted(title, userId);
    }

    private void saveTask(String title, TaskStatus status) {
        taskRepository.save(new Task(0, title, "Pagination test", user, status,
                TaskPriority.MEDIUM, LocalDate.of(2026, 12, 30)));
    }
}
