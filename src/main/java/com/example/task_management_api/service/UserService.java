
package com.example.task_management_api.service;

import com.example.task_management_api.dto.ChangePasswordRequestDTO;
import com.example.task_management_api.exception.DuplicateResourceException;
import com.example.task_management_api.exception.ResourceNotFoundException;
import com.example.task_management_api.model.User;
import com.example.task_management_api.repository.UserRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

// Handles the business logic for users
@Service
public class UserService {

    private final UserRepository userRepository;
    private final TaskExistenceChecker taskExistenceChecker;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection - @Lazy breaks circular dependency with TaskService
    public UserService(UserRepository userRepository,
                       @Lazy TaskExistenceChecker taskExistenceChecker,
                       PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.taskExistenceChecker = taskExistenceChecker;
        this.passwordEncoder = passwordEncoder;
    }

    // Creates a user after checking duplicate email and hashing the password
    public User createUser(User user) {

        User existingUser = userRepository.findByEmail(user.getEmail());

        if (existingUser != null) {
            throw new DuplicateResourceException("Email already exists");
        }

        String hashedPassword = passwordEncoder.encode(user.getPasswordHash());

        user.setPasswordHash(hashedPassword);

        return userRepository.save(user);
    }

    // Retrieves all users
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Retrieves a user by ID
    public User getUserById(int id) {

        User user = userRepository.findById(id);

        if (user == null) {
            throw new ResourceNotFoundException("User not found");
        }

        return user;
    }

    // Updates a user after checking existence and duplicate email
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

        User user = getUserById(userId);

        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                user.getPasswordHash())) {

            throw new IllegalArgumentException("Current password is incorrect");
        }

        String newPasswordHash =
                passwordEncoder.encode(request.getNewPassword());

        userRepository.updatePasswordHash(userId, newPasswordHash);
    }

    // Deletes a user only if they exist and have no assigned tasks
    public boolean deleteUser(int id) {

        getUserById(id);

        if (taskExistenceChecker.hasTasksForUser(id)) {
            throw new IllegalStateException(
                    "Cannot delete user because tasks are assigned to them"
            );
        }

        return userRepository.deleteById(id);
    }
}
