package com.example.task_management_api.dto;

public record EmailRequestDTO(int taskId, String title, String recipient) {
}
