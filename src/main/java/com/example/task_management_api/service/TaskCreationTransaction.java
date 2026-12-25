package com.example.task_management_api.service;

import com.example.task_management_api.dto.TaskRequestDTO;
import com.example.task_management_api.dto.TaskResponseDTO;
import com.example.task_management_api.mapper.TaskMapper;
import com.example.task_management_api.model.EmailJob;
import com.example.task_management_api.model.IdempotencyRecord;
import com.example.task_management_api.model.Task;
import com.example.task_management_api.repository.EmailJobRepository;
import com.example.task_management_api.repository.IdempotencyRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class TaskCreationTransaction {

    private final TaskService taskService;
    private final TaskMapper taskMapper;
    private final EmailJobRepository emailJobRepository;
    private final IdempotencyRecordRepository idempotencyRepository;

    public TaskCreationTransaction(TaskService taskService, TaskMapper taskMapper,
                                   EmailJobRepository emailJobRepository,
                                   IdempotencyRecordRepository idempotencyRepository) {
        this.taskService = taskService;
        this.taskMapper = taskMapper;
        this.emailJobRepository = emailJobRepository;
        this.idempotencyRepository = idempotencyRepository;
    }

    @Transactional
    public TaskResponseDTO create(String key, String requestHash, TaskRequestDTO request) {
        Instant now = Instant.now();
        var existing = idempotencyRepository.findById(key).orElse(null);
        if (existing != null && existing.getExpiresAt().isAfter(now)) {
            return replay(existing, requestHash);
        }
        if (existing != null) {
            idempotencyRepository.delete(existing);
            idempotencyRepository.flush();
        }

        Task created = taskService.createTask(taskMapper.toEntity(request), request.getUserId());
        String recipient = created.getUser().getEmail();
        if (recipient == null || recipient.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Task assignee has no email address");
        }
        emailJobRepository.save(new EmailJob(created, recipient, created.getTitle(), now));

        TaskResponseDTO response = taskMapper.toResponseDTO(created);
        IdempotencyRecord record = new IdempotencyRecord(
                key, requestHash, response.getId(), response.getTitle(),
                response.getDescription(), response.getStatus().name(), response.getUserId(),
                response.getPriority().name(), response.getDueDate(), now,
                now.plus(24, ChronoUnit.HOURS));
        idempotencyRepository.saveAndFlush(record);
        return response;
    }

    private TaskResponseDTO replay(IdempotencyRecord record, String requestHash) {
        return record.responseFor(requestHash);
    }
}
