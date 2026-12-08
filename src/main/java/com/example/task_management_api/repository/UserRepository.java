
package com.example.task_management_api.repository;

import com.example.task_management_api.model.User;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Marks this class as a Spring-managed repository component
@Repository
public class UserRepository {

    // Maintains the next available user ID
    private int nextId = 1;

    // Temporary in-memory storage using user ID as the key
    private final Map<Integer, User> users = new HashMap<>();

    // Adds a new user and automatically assigns a unique ID
    public User save(User user) {
        user.setId(nextId++);
        users.put(user.getId(), user);
        return user;
    }

    // Retrieves all users stored in the repository
    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }

    // Finds and returns a user using their unique ID
    public User findById(int id) {
        return users.get(id);
    }

    // Updates the details of an existing user
    public User update(User updatedUser) {
        User existingUser = findById(updatedUser.getId());

        if (existingUser != null) {
            existingUser.setName(updatedUser.getName());
            existingUser.setEmail(updatedUser.getEmail());

            return existingUser;
        }

        return null;
    }

    // Removes a user from the repository using their ID
    public boolean deleteById(int id) {
        return users.remove(id) != null;
    }

    // Finds a user using their email address
    public User findByEmail(String email) {
        for (User user : users.values()) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return user;
            }
        }
        return null;
    }
}
