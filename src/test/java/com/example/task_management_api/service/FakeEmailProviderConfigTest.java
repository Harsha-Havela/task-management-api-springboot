package com.example.task_management_api.service;

import com.example.task_management_api.repository.ProviderSentEmailRepository;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.*;

class FakeEmailProviderConfigTest {

    private final ProviderSentEmailRepository mockRepository = Mockito.mock(ProviderSentEmailRepository.class);

    @Test
    void rejectsNaNFailureRate() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new FakeEmailProvider(mockRepository, Double.NaN, 0));
        assertTrue(exception.getMessage().contains("mock.failure-rate must be between 0 and 1"));
    }

    @Test
    void rejectsNegativeFailureRate() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new FakeEmailProvider(mockRepository, -0.1, 0));
        assertTrue(exception.getMessage().contains("mock.failure-rate must be between 0 and 1"));
    }

    @Test
    void rejectsFailureRateAboveOne() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new FakeEmailProvider(mockRepository, 1.1, 0));
        assertTrue(exception.getMessage().contains("mock.failure-rate must be between 0 and 1"));
    }

    @Test
    void rejectsNegativeDelay() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new FakeEmailProvider(mockRepository, 0, -1));
        assertTrue(exception.getMessage().contains("mock.delay-ms cannot be negative"));
    }

    @Test
    void acceptsValidConfiguration() {
        assertDoesNotThrow(() -> new FakeEmailProvider(mockRepository, 0.0, 0));
        assertDoesNotThrow(() -> new FakeEmailProvider(mockRepository, 0.5, 100));
        assertDoesNotThrow(() -> new FakeEmailProvider(mockRepository, 1.0, 1000));
    }
}
