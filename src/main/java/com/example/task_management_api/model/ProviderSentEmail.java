package com.example.task_management_api.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "provider_sent_emails")
public class ProviderSentEmail {

    @Id
    @Column(name = "idempotency_key", length = 100, nullable = false, unique = true)
    private String idempotencyKey;

    @Column(name = "task_id", nullable = false)
    private int taskId;

    @Column(name = "recipient", nullable = false, length = 150)
    private String recipient;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "sent_at", nullable = false)
    private Instant sentAt;

    protected ProviderSentEmail() {
    }

    public ProviderSentEmail(String idempotencyKey, int taskId, String recipient, 
                             String title, Instant sentAt) {
        this.idempotencyKey = idempotencyKey;
        this.taskId = taskId;
        this.recipient = recipient;
        this.title = title;
        this.sentAt = sentAt;
    }

    public String getIdempotencyKey() { return idempotencyKey; }
    public int getTaskId() { return taskId; }
    public String getRecipient() { return recipient; }
    public String getTitle() { return title; }
    public Instant getSentAt() { return sentAt; }
}
