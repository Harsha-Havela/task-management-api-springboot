
package com.example.task_management_api.repository;

import com.example.task_management_api.model.User;
import org.springframework.stereotype.Repository;

import java.util.List;

// Handles database operations for users
@Repository
public class UserRepository {

    private final UserJpaRepository userJpaRepository;

    public UserRepository(UserJpaRepository userJpaRepository) {
        this.userJpaRepository = userJpaRepository;
    }

    // Saves a new user
    public User save(User user) {
        return userJpaRepository.save(user);
    }

    // Retrieves all users
    public List<User> findAll() {
        return userJpaRepository.findAll();
    }

    // Finds a user by ID
    public User findById(int id) {
        return userJpaRepository.findById(id).orElse(null);
    }

    // Updates the name and email of an existing user
    public User update(User updatedUser) {

        User existingUser = findById(updatedUser.getId());

        if (existingUser == null) {
            return null;
        }

        existingUser.setName(updatedUser.getName());
        existingUser.setEmail(updatedUser.getEmail());

        return userJpaRepository.save(existingUser);
    }

    // Updates the password hash of an existing user
    public boolean updatePasswordHash(int userId, String newPasswordHash) {

        User existingUser = findById(userId);

        if (existingUser == null) {
            return false;
        }

        existingUser.setPasswordHash(newPasswordHash);

        userJpaRepository.save(existingUser);

        return true;
    }

    // Removes a user using their ID
    public boolean deleteById(int id) {

        User existingUser = findById(id);

        if (existingUser == null) {
            return false;
        }

        userJpaRepository.delete(existingUser);

        return true;
    }

    // Finds a user using their email address
    public User findByEmail(String email) {
        return userJpaRepository.findByEmailIgnoreCase(email);
    }
}
