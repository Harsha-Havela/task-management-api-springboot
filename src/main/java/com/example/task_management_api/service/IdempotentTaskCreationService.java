package com.example.task_management_api.service;

import com.example.task_management_api.dto.TaskRequestDTO;
import com.example.task_management_api.dto.TaskResponseDTO;
import com.example.task_management_api.model.IdempotencyRecord;
import com.example.task_management_api.repository.IdempotencyRecordRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class IdempotentTaskCreationService {

    private final TaskCreationTransaction transaction;
    private final IdempotencyRecordRepository repository;
    private final TaskRequestHasher requestHasher;

    public IdempotentTaskCreationService(TaskCreationTransaction transaction,
                                         IdempotencyRecordRepository repository,
                                         TaskRequestHasher requestHasher) {
        this.transaction = transaction;
        this.repository = repository;
        this.requestHasher = requestHasher;
    }

    public TaskResponseDTO create(String key, TaskRequestDTO request) {
        String requestHash = requestHasher.hash(request);
        IdempotencyRecord existing = repository.findById(key).orElse(null);
        if (existing != null && existing.getExpiresAt().isAfter(Instant.now())) {
            return replay(existing, requestHash);
        }

        try {
            return transaction.create(key, requestHash, request);
        } catch (DataIntegrityViolationException exception) {
            IdempotencyRecord winner = repository.findById(key).orElse(null);
            if (winner == null || !winner.getExpiresAt().isAfter(Instant.now())) {
                throw exception;
            }
            return replay(winner, requestHash);
        }
    }

    private TaskResponseDTO replay(IdempotencyRecord record, String requestHash) {
        return record.responseFor(requestHash);
    }
}
