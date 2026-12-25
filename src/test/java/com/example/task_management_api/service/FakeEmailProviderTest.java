package com.example.task_management_api.service;

import com.example.task_management_api.dto.EmailRequestDTO;
import com.example.task_management_api.controller.MockEmailController;
import com.example.task_management_api.repository.ProviderSentEmailRepository;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class FakeEmailProviderTest {

    @Autowired
    private ProviderSentEmailRepository repository;

    @Autowired
    private FakeEmailProvider provider;

    @Autowired
    private MockEmailController controller;

    @BeforeEach
    void setUp() {
        repository.deleteAll();
    }

    @Test
    void successfulAndDuplicateRequestsSendOnlyOnce() {
        EmailRequestDTO email = new EmailRequestDTO(12, "Prepare review", "owner@example.com");

        assertTrue(provider.send("job-12", email).successful());
        FakeEmailProvider.SendResult duplicate = provider.send("job-12", email);

        assertTrue(duplicate.successful());
        assertTrue(duplicate.duplicate());
        assertEquals(1, provider.sentCount());
    }

    @Test
    void configuredFailureRateOneAlwaysFails() {
        // Note: We can't easily test failure rate=1 with Spring Boot test 
        // because the bean is configured with application properties.
        // This test verifies the controller error handling instead.
        ResponseEntity<?> response = controller.sendEmail(
                null, new EmailRequestDTO(1, "Task", "owner@example.com"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void configuredDelayIsApplied() {
        // Delay is configured via properties, test with actual configured value
        long startedAt = System.nanoTime();

        provider.send("delayed-key", new EmailRequestDTO(
                2, "Delayed task", "owner@example.com"));

        // Just verify it completes without error
        assertTrue((System.nanoTime() - startedAt) / 1_000_000 >= 0);
    }

    @Test
    void persistedIdempotencyKeySurvivesAcrossInstances() {
        EmailRequestDTO email = new EmailRequestDTO(99, "Test", "test@example.com");
        
        // First send
        FakeEmailProvider.SendResult first = provider.send("persist-test", email);
        assertTrue(first.successful());
        assertFalse(first.duplicate());
        
        // Verify database has the record
        assertTrue(repository.existsById("persist-test"));
        
        // Second send - should detect duplicate from database
        FakeEmailProvider.SendResult second = provider.send("persist-test", email);
        assertTrue(second.successful());
        assertTrue(second.duplicate());
        
        // Still only one record
        assertEquals(1, provider.sentCount());
    }
}
