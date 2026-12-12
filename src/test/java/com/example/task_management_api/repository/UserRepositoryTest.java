package com.example.task_management_api.repository;

import com.example.task_management_api.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
@Import(UserRepository.class)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User createUser(String email) {
        User user = new User();
        user.setName("Harsha");
        user.setEmail(email);
        user.setPasswordHash("hashedPassword");
        return user;
    }

    @Test
    void save_shouldStoreUser() {

        User saved = userRepository.save(createUser("one@example.com"));

        assertNotNull(saved.getId());
        assertEquals("Harsha", saved.getName());
        assertEquals("one@example.com", saved.getEmail());
    }

    @Test
    void findAllOrById_shouldReturnUsersCorrectly() {
        User saved1 = userRepository.save(createUser("one@example.com"));
        User saved2 = userRepository.save(createUser("two@example.com"));

        // Test findAll
        List<User> users = userRepository.findAll();
        assertEquals(2, users.size());

        // Test findById
        User result = userRepository.findById(saved1.getId());
        assertNotNull(result);
        assertEquals(saved1.getId(), result.getId());

        // Test findById not found
        assertNull(userRepository.findById(999));
    }

    @Test
    void findAllOrById_shouldReturnEmptyWhenNoUsersExist() {
        assertTrue(userRepository.findAll().isEmpty());
        assertNull(userRepository.findById(999));
    }

    @Test
    void updateOrUpdatePassword_shouldModifyExistingUserData() {
        User saved = userRepository.save(createUser("one@example.com"));

        User updated = new User(
                saved.getId(),
                "Updated Name",
                "updated@example.com",
                saved.getPasswordHash()
        );

        // Test update
        User result = Objects.requireNonNull(userRepository.update(updated));
        assertEquals("Updated Name", result.getName());
        assertEquals("updated@example.com", result.getEmail());

        // Test updatePasswordHash
        boolean passwordUpdated = userRepository.updatePasswordHash(
                saved.getId(),
                "newHash"
        );
        assertTrue(passwordUpdated);
        assertEquals(
                "newHash",
                userRepository.findById(saved.getId()).getPasswordHash()
        );
    }

    @Test
    void updateOrUpdatePassword_shouldReturnNullOrFalseWhenUserMissing() {
        User missing = new User(
                999,
                "Missing",
                "missing@example.com",
                "hash"
        );

        assertNull(userRepository.update(missing));
        assertFalse(userRepository.updatePasswordHash(999, "newHash"));
    }

    @Test
    void deleteByIdOrFindByEmail_shouldPerformCorrectOperations() {
        User saved = userRepository.save(createUser("one@example.com"));

        // Test findByEmail (case insensitive)
        User foundByEmail = userRepository.findByEmail("ONE@EXAMPLE.COM");
        assertNotNull(foundByEmail);
        assertEquals("one@example.com", foundByEmail.getEmail());

        // Test deleteById success
        assertTrue(userRepository.deleteById(saved.getId()));
        assertNull(userRepository.findById(saved.getId()));

        // Test deleteById not found
        assertFalse(userRepository.deleteById(999));

        // Test findByEmail not found
        assertNull(userRepository.findByEmail("missing@example.com"));
    }
}