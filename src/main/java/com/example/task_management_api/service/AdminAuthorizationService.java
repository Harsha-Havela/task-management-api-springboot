package com.example.task_management_api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AdminAuthorizationService {

    private final Set<Integer> adminUserIds;

    public AdminAuthorizationService(@Value("${app.admin.user-ids:}") String configuredIds) {
        this.adminUserIds = Arrays.stream(configuredIds.split(","))
                .map(String::trim)
                .filter(value -> !value.isEmpty())
                .map(Integer::parseInt)
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean isAdmin(int userId) {
        return adminUserIds.contains(userId);
    }
}
