
package com.example.task_management_api.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void shouldCreateAndManipulateUserWithAllFields() {
        // Test constructor
        User user = new User(
                1,
                "Harsha",
                "harsha@example.com",
                "hashedPassword"
        );

        assertEquals(1, user.getId());
        assertEquals("Harsha", user.getName());
        assertEquals("harsha@example.com", user.getEmail());
        assertEquals("hashedPassword", user.getPasswordHash());
        
        // Test setters
        user.setId(2);
        user.setName("Updated Name");
        user.setEmail("updated@example.com");
        user.setPasswordHash("newHash");

        assertEquals(2, user.getId());
        assertEquals("Updated Name", user.getName());
        assertEquals("updated@example.com", user.getEmail());
        assertEquals("newHash", user.getPasswordHash());
    }

    @Test
    void shouldCreateUserUsingDefaultConstructor() {
        User user = new User();

        assertNotNull(user);
    }
}
