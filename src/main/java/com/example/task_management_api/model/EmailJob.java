package com.example.task_management_api.model;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "email_jobs", indexes = {
        @Index(name = "idx_email_jobs_ready", columnList = "status, next_attempt_at, claimed_until")
})
public class EmailJob {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_id", nullable = false)
    private Long taskId;

    @Column(nullable = false, length = 150)
    private String recipient;

    @Column(nullable = false, length = 150)
    private String taskTitle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private EmailJobStatus status;

    @Column(nullable = false)
    private int attempts;

    @Column(name = "next_attempt_at", nullable = false)
    private Instant nextAttemptAt;

    @Column(name = "claim_token", length = 36)
    private String claimToken;

    @Column(name = "claimed_until")
    private Instant claimedUntil;

    @Column(name = "last_error", length = 200)
    private String lastError;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected EmailJob() {
    }

    public EmailJob(Task task, String recipient, String taskTitle, Instant now) {
        this.taskId = (long) task.getId();
        this.recipient = recipient;
        this.taskTitle = taskTitle;
        this.status = EmailJobStatus.PENDING;
        this.attempts = 0;
        this.nextAttemptAt = now;
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void claim(String token, Instant until, Instant now) {
        this.claimToken = token;
        this.claimedUntil = until;
        this.updatedAt = now;
    }

    public void complete(String token, Instant now) {
        if (!token.equals(this.claimToken) || this.status != EmailJobStatus.PENDING) {
            return;
        }
        this.status = EmailJobStatus.DONE;
        clearClaim();
        this.updatedAt = now;
    }

    public void fail(String token, Instant now, String error) {
        if (!token.equals(this.claimToken) || this.status != EmailJobStatus.PENDING) {
            return;
        }
        this.attempts++;
        this.lastError = error;
        if (this.attempts >= 5) {
            this.status = EmailJobStatus.DEAD;
        } else {
            this.nextAttemptAt = now.plusSeconds(1L << this.attempts);
        }
        clearClaim();
        this.updatedAt = now;
    }

    public void retry(Instant now) {
        this.status = EmailJobStatus.PENDING;
        this.attempts = 0;
        this.nextAttemptAt = now;
        this.lastError = null;
        clearClaim();
        this.updatedAt = now;
    }

    private void clearClaim() {
        this.claimToken = null;
        this.claimedUntil = null;
    }

    public Long getId() { return id; }
    public Long getTaskId() { return taskId; }
    public String getRecipient() { return recipient; }
    public String getTaskTitle() { return taskTitle; }
    public EmailJobStatus getStatus() { return status; }
    public int getAttempts() { return attempts; }
    public Instant getNextAttemptAt() { return nextAttemptAt; }
    public String getClaimToken() { return claimToken; }
    public Instant getClaimedUntil() { return claimedUntil; }
    public String getLastError() { return lastError; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
