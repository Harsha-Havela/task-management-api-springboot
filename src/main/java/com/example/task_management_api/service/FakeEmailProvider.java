package com.example.task_management_api.service;

import com.example.task_management_api.dto.EmailRequestDTO;
import com.example.task_management_api.model.ProviderSentEmail;
import com.example.task_management_api.repository.ProviderSentEmailRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class FakeEmailProvider {

    private static final Logger log = LoggerFactory.getLogger(FakeEmailProvider.class);

    private final ProviderSentEmailRepository repository;
    private final double failureRate;
    private final long delayMs;

    public FakeEmailProvider(
            ProviderSentEmailRepository repository,
            @org.springframework.beans.factory.annotation.Value("${mock.failure-rate:0.0}") double failureRate,
            @org.springframework.beans.factory.annotation.Value("${mock.delay-ms:0}") long delayMs) {
        if (Double.isNaN(failureRate) || failureRate < 0 || failureRate > 1) {
            throw new IllegalArgumentException("mock.failure-rate must be between 0 and 1");
        }
        if (delayMs < 0) {
            throw new IllegalArgumentException("mock.delay-ms cannot be negative");
        }
        this.repository = repository;
        this.failureRate = failureRate;
        this.delayMs = delayMs;
    }

    @Transactional
    public SendResult send(String key, EmailRequestDTO email) {
        // Check if already sent (database lookup survives restart)
        if (repository.existsById(key)) {
            return new SendResult(true, true);
        }

        // Apply configured delay
        try {
            if (delayMs > 0) {
                Thread.sleep(delayMs);
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            return new SendResult(false, false);
        }

        // Simulate random failure
        if (ThreadLocalRandom.current().nextDouble() < failureRate) {
            return new SendResult(false, false);
        }

        // Atomically record the successful send
        try {
            ProviderSentEmail record = new ProviderSentEmail(
                    key, email.taskId(), email.recipient(), email.title(), Instant.now());
            repository.save(record);
            log.info("Fake email sent idempotencyKey={} recipient={} taskId={} title={}",
                    key, email.recipient(), email.taskId(), email.title());
            return new SendResult(true, false);
        } catch (DataIntegrityViolationException exception) {
            // Concurrent request with same key - treat as duplicate
            return new SendResult(true, true);
        }
    }

    public long sentCount() {
        return repository.count();
    }

    public record SendResult(boolean successful, boolean duplicate) {
    }
}

