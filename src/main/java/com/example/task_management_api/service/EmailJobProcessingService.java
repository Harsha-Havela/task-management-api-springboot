package com.example.task_management_api.service;

import com.example.task_management_api.dto.EmailJobResponseDTO;
import com.example.task_management_api.model.EmailJob;
import com.example.task_management_api.model.EmailJobStatus;
import com.example.task_management_api.repository.EmailJobRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class EmailJobProcessingService {

    private final EmailJobRepository repository;

    public EmailJobProcessingService(EmailJobRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public List<ClaimedEmailJob> claimBatch(Instant now) {
        List<EmailJob> jobs = repository.findClaimableJobs(
                EmailJobStatus.PENDING, now, PageRequest.of(0, 10));
        return jobs.stream().map(job -> {
            String claimToken = UUID.randomUUID().toString();
            job.claim(claimToken, now.plusSeconds(30), now);
            return new ClaimedEmailJob(job.getId(), claimToken,
                    Math.toIntExact(job.getTaskId()), job.getTaskTitle(), job.getRecipient());
        }).toList();
    }

    @Transactional
    public void complete(long id, String claimToken, Instant now) {
        repository.findByIdAndClaimToken(id, claimToken)
                .ifPresent(job -> job.complete(claimToken, now));
    }

    @Transactional
    public void failed(long id, String claimToken, Instant now, String error) {
        repository.findByIdAndClaimToken(id, claimToken)
                .ifPresent(job -> job.fail(claimToken, now, error));
    }

    @Transactional(readOnly = true)
    public List<EmailJobResponseDTO> list(EmailJobStatus status) {
        return repository.findByStatusOrderByCreatedAtDesc(status).stream()
                .map(job -> new EmailJobResponseDTO(job.getId(), Math.toIntExact(job.getTaskId()),
                        job.getRecipient(), job.getStatus(), job.getAttempts(),
                        job.getNextAttemptAt(), job.getCreatedAt(), job.getLastError()))
                .toList();
    }

    @Transactional
    public EmailJobResponseDTO retry(long id, Instant now) {
        EmailJob job = repository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Email job not found"));
        if (job.getStatus() != EmailJobStatus.DEAD) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Only DEAD jobs can be retried");
        }
        job.retry(now);
        return new EmailJobResponseDTO(job.getId(), Math.toIntExact(job.getTaskId()),
                job.getRecipient(), job.getStatus(), job.getAttempts(),
                job.getNextAttemptAt(), job.getCreatedAt(), job.getLastError());
    }
}
