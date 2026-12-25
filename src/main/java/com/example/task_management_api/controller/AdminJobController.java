package com.example.task_management_api.controller;

import com.example.task_management_api.dto.EmailJobResponseDTO;
import com.example.task_management_api.model.EmailJobStatus;
import com.example.task_management_api.service.AdminAuthorizationService;
import com.example.task_management_api.service.EmailJobProcessingService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/admin/jobs")
public class AdminJobController {

    private final EmailJobProcessingService jobs;
    private final AdminAuthorizationService authorization;

    public AdminJobController(EmailJobProcessingService jobs,
                              AdminAuthorizationService authorization) {
        this.jobs = jobs;
        this.authorization = authorization;
    }

    @GetMapping
    public List<EmailJobResponseDTO> list(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam EmailJobStatus status) {
        requireAdmin(jwt);
        return jobs.list(status);
    }

    @PostMapping("/{id}/retry")
    public EmailJobResponseDTO retry(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable long id) {
        requireAdmin(jwt);
        return jobs.retry(id, Instant.now());
    }

    private void requireAdmin(Jwt jwt) {
        int userId = Integer.parseInt(jwt.getSubject());
        if (!authorization.isAdmin(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Admin access is required");
        }
    }
}
