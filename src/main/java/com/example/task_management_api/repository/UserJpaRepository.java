
package com.example.task_management_api.repository;

import com.example.task_management_api.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserJpaRepository extends JpaRepository<User, Integer> {
    User findByEmailIgnoreCase(String email);
}
