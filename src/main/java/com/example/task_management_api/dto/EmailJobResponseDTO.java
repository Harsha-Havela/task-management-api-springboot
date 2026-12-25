package com.example.task_management_api.dto;

import com.example.task_management_api.model.EmailJobStatus;

import java.time.Instant;

public record EmailJobResponseDTO(
        Long id,
        int taskId,
        String recipient,
        EmailJobStatus status,
        int attempts,
        Instant nextAttemptAt,
        Instant createdAt,
        String lastError) {
}
