package com.example.task_management_api.repository;

import com.example.task_management_api.model.ProviderSentEmail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProviderSentEmailRepository extends JpaRepository<ProviderSentEmail, String> {
}
