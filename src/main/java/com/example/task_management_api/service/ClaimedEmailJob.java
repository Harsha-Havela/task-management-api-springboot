package com.example.task_management_api.service;

public record ClaimedEmailJob(long id, String claimToken, int taskId,
                              String title, String recipient) {
}
