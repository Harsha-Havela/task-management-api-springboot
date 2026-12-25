package com.example.task_management_api.controller;

import com.example.task_management_api.dto.EmailRequestDTO;
import com.example.task_management_api.service.FakeEmailProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class MockEmailController {

    private final FakeEmailProvider provider;

    public MockEmailController(FakeEmailProvider provider) {
        this.provider = provider;
    }

    @PostMapping("/mock/email")
    public ResponseEntity<Map<String, Object>> sendEmail(
            @RequestHeader(name = "Idempotency-Key", required = false) String key,
            @RequestBody EmailRequestDTO request) {
        if (key == null || key.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Idempotency-Key is required"));
        }
        FakeEmailProvider.SendResult result = provider.send(key, request);
        if (!result.successful()) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Fake email provider failed"));
        }
        return ResponseEntity.ok(Map.of("sent", true, "duplicate", result.duplicate()));
    }
}
