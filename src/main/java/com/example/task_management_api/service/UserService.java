
package com.example.task_management_api.service;

import com.example.task_management_api.dto.ChangePasswordRequestDTO;
import com.example.task_management_api.exception.DuplicateResourceException;
import com.example.task_management_api.exception.ResourceNotFoundException;
import com.example.task_management_api.model.User;
import com.example.task_management_api.repository.TaskRepository;
import com.example.task_management_api.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

// Marks this class as a Spring-managed service component
@Service
public class UserService {

    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection for repositories and password encoder
    public UserService(UserRepository userRepository,
                       TaskRepository taskRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Creates a new user after checking for duplicate email and hashing the password
    public User createUser(User user) {

        User existingUser = userRepository.findByEmail(user.getEmail());

        if (existingUser != null) {
            throw new DuplicateResourceException("Email already exists");
        }

        // Hashes the original password before storing the user
        String hashedPassword = passwordEncoder.encode(user.getPasswordHash());

        user.setPasswordHash(hashedPassword);

        return userRepository.save(user);
    }

    // Retrieves all users from the repository
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Returns a user by ID or throws an exception if the user does not exist
    public User getUserById(int id) {
        User user = userRepository.findById(id);

        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }

        return user;
    }

    // Updates a user after checking for existence and duplicate email
    public User updateUser(User user) {

        User existingUser = userRepository.findById(user.getId());

        if (existingUser == null) {
            throw new ResourceNotFoundException("User not found");
        }

        User emailUser = userRepository.findByEmail(user.getEmail());

        if (emailUser != null && emailUser.getId() != user.getId()) {
            throw new DuplicateResourceException("Email already exists");
        }

        return userRepository.update(user);
    }


    // Changes a user's password after verifying the current password
    public void changePassword(int userId, ChangePasswordRequestDTO request) {

        User user = userRepository.findById(userId);

        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }

        // Verify the current password against the stored BCrypt hash
        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        // Hash the new password before storing it
        String newPasswordHash = passwordEncoder.encode(request.getNewPassword());

        user.setPasswordHash(newPasswordHash);
    }


    // Deletes a user only if they exist and have no assigned tasks
    public boolean deleteUser(int id) {

        User user = userRepository.findById(id);

        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }

        if (taskRepository.existsByUserId(id)) {
            throw new IllegalStateException(
                    "Cannot delete user because tasks are assigned to them"
            );
        }

        return userRepository.deleteById(id);
    }
}
