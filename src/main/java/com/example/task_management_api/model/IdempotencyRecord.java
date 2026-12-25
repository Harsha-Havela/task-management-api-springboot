package com.example.task_management_api.model;

import com.example.task_management_api.dto.TaskResponseDTO;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Entity
@Table(name = "idempotency_records", indexes = {
        @Index(name = "idx_idempotency_expires_at", columnList = "expires_at")
})
public class IdempotencyRecord {

    @Id
    @Column(name = "idempotency_key", length = 36, nullable = false, unique = true)
    private String key;

    @Column(name = "request_hash", length = 64, nullable = false)
    private String requestHash;

    @Column(name = "result_task_id", nullable = false)
    private int taskId;

    @Column(name = "result_title", nullable = false, length = 150)
    private String title;

    @Column(name = "result_description", length = 500)
    private String description;

    @Column(name = "result_status", nullable = false, length = 24)
    private String status;

    @Column(name = "result_user_id", nullable = false)
    private int userId;

    @Column(name = "result_priority", nullable = false, length = 24)
    private String priority;

    @Column(name = "result_due_date")
    private LocalDate dueDate;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    protected IdempotencyRecord() {
    }

    public IdempotencyRecord(String key, String requestHash, int taskId, String title,
                             String description, String status, int userId, String priority,
                             LocalDate dueDate, Instant createdAt, Instant expiresAt) {
        this.key = key;
        this.requestHash = requestHash;
        this.taskId = taskId;
        this.title = title;
        this.description = description;
        this.status = status;
        this.userId = userId;
        this.priority = priority;
        this.dueDate = dueDate;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public String getKey() { return key; }
    public String getRequestHash() { return requestHash; }
    public int getTaskId() { return taskId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public int getUserId() { return userId; }
    public String getPriority() { return priority; }
    public LocalDate getDueDate() { return dueDate; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getExpiresAt() { return expiresAt; }

    public TaskResponseDTO toResponse() {
        return new TaskResponseDTO(taskId, title, description,
                TaskStatus.valueOf(status), userId, TaskPriority.valueOf(priority), dueDate);
    }

    public TaskResponseDTO responseFor(String requestHash) {
        if (!this.requestHash.equals(requestHash)) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Idempotency-Key was already used with a different request");
        }
        return toResponse();
    }
}
