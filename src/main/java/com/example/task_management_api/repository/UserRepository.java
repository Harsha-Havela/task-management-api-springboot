
package com.example.task_management_api.repository;

import com.example.task_management_api.model.User;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

// Marks this class as a Spring-managed repository component
@Repository
public class UserRepository {

    // Maintains the next available user ID
    private int nextId = 1;

    // Temporary in-memory storage for all users
    private List<User> users = new ArrayList<>();

    // Adds a new user and automatically assigns a unique ID
    public User save(User user) {
        user.setId(nextId++);
        users.add(user);
        return user;
    }

    // Retrieves all users stored in the repository
    public List<User> findAll() {
        return users;
    }

    // Finds and returns a user using their unique ID
    public User findById(int id) {
        for (User user : users) {
            if (user.getId() == id) {
                return user;
            }
        }
        return null;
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
        User user = findById(id);

        if (user != null) {
            users.remove(user);
            return true;
        }

        return false;
    }

    // Finds a user using their email address
    public User findByEmail(String email) {
        for (User user : users) {
            if (user.getEmail().equalsIgnoreCase(email)) {
                return user;
            }
        }
        return null;
    }
}
