package com.example.task_management_api.service;

import com.example.task_management_api.dto.EmailRequestDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class EmailJobWorker {

    private static final Logger log = LoggerFactory.getLogger(EmailJobWorker.class);

    private final EmailJobProcessingService jobs;
    private final EmailProviderClient provider;

    public EmailJobWorker(EmailJobProcessingService jobs, EmailProviderClient provider) {
        this.jobs = jobs;
        this.provider = provider;
    }

    @Scheduled(fixedDelayString = "${email.worker.fixed-delay-ms:1000}",
            initialDelayString = "${email.worker.initial-delay-ms:1000}")
    public void processBatch() {
        for (ClaimedEmailJob job : jobs.claimBatch(Instant.now())) {
            try {
                provider.send(job.id(), new EmailRequestDTO(
                        job.taskId(), job.title(), job.recipient()));
                jobs.complete(job.id(), job.claimToken(), Instant.now());
            } catch (Exception exception) {
                log.warn("Email job {} failed on provider call ({})",
                        job.id(), exception.getClass().getSimpleName());
                jobs.failed(job.id(), job.claimToken(), Instant.now(),
                        exception.getClass().getSimpleName());
            }
        }
    }
}
