package com.example.task_management_api.service;

import com.example.task_management_api.dto.TaskRequestDTO;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Component
public class TaskRequestHasher {

    public String hash(TaskRequestDTO request) {
        String canonical = field(request.getTitle())
                + field(request.getDescription())
                + field(request.getStatus())
                + field(request.getUserId())
                + field(request.getPriority())
                + field(request.getDueDate());
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(canonical.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }

    private String field(Object value) {
        String text = value == null ? "" : value.toString();
        return text.length() + ":" + text + "|";
    }
}
