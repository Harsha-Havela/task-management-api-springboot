package com.example.task_management_api.dto;

import java.util.List;

public record TaskPageResponseDTO(List<TaskResponseDTO> items, String nextCursor) {
}
