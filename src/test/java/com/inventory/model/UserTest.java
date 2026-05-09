package com.inventory.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;

class UserTest {
    
    @Test
    void testUserCreation() {
        User user = new User("testuser", "hashedpassword123", "STAFF");
        assertNotNull(user);
        assertEquals("testuser", user.getUsername());
        assertEquals("hashedpassword123", user.getPasswordHash());
        assertEquals("STAFF", user.getRole());
        assertNotNull(user.getCreatedAt());
    }
    
    @Test
    void testValidation() {
        User user = new User();
        
        // Test invalid user
        assertFalse(user.isValid());
        
        // Set valid data
        user.setUsername("validuser");
        user.setPasswordHash("$2a$12$hashedpasswordthatis60characterslong123456789012345678901");
        user.setRole("ADMIN");
        
        assertTrue(user.isValid());
    }
    
    @Test
    void testUsernameValidation() {
        User user = new User();
        
        // Test null username
        assertFalse(user.validateUsername());
        
        // Test too short username
        user.setUsername("ab");
        assertFalse(user.validateUsername());
        
        // Test too long username
        user.setUsername("a".repeat(51));
        assertFalse(user.validateUsername());
        
        // Test invalid characters
        user.setUsername("user@name");
        assertFalse(user.validateUsername());
        
        // Test valid username
        user.setUsername("valid_user123");
        assertTrue(user.validateUsername());
    }
    
    @Test
    void testRoleValidation() {
        User user = new User();
        
        // Test null role
        assertFalse(user.validateRole());
        
        // Test invalid role
        user.setRole("MANAGER");
        assertFalse(user.validateRole());
        
        // Test valid roles
        user.setRole("ADMIN");
        assertTrue(user.validateRole());
        
        user.setRole("STAFF");
        assertTrue(user.validateRole());
    }
    
    @Test
    void testPasswordHashValidation() {
        User user = new User();
        
        // Test null password hash
        assertFalse(user.validatePasswordHash());
        
        // Test too short password hash (BCrypt hashes are 60 chars)
        user.setPasswordHash("short");
        assertFalse(user.validatePasswordHash());
        
        // Test valid password hash
        user.setPasswordHash("$2a$12$hashedpasswordthatis60characterslong123456789012345678901");
        assertTrue(user.validatePasswordHash());
    }
    
    @Test
    void testRoleMethods() {
        User admin = new User("admin", "hash", "ADMIN");
        User staff = new User("staff", "hash", "STAFF");
        
        assertTrue(admin.isAdmin());
        assertFalse(admin.isStaff());
        
        assertTrue(staff.isStaff());
        assertFalse(staff.isAdmin());
    }
    
    @Test
    void testUpdateLastLogin() {
        User user = new User("test", "hash", "STAFF");
        assertNull(user.getLastLogin());
        
        user.updateLastLogin();
        assertNotNull(user.getLastLogin());
    }
    
    @Test
    void testEqualsAndHashCode() {
        User user1 = new User(1, "user1", "hash1", "ADMIN");
        User user2 = new User(1, "user1", "hash2", "ADMIN");
        User user3 = new User(2, "user2", "hash3", "STAFF");
        
        // Test equals
        assertEquals(user1, user2);
        assertNotEquals(user1, user3);
        
        // Test hashCode consistency
        assertEquals(user1.hashCode(), user2.hashCode());
        assertNotEquals(user1.hashCode(), user3.hashCode());
    }
    
    @Test
    void testToString() {
        User user = new User(1, "testuser", "hash", "STAFF");
        String str = user.toString();
        
        assertTrue(str.contains("id=1"));
        assertTrue(str.contains("username='testuser'"));
        assertTrue(str.contains("role='STAFF'"));
    }
    
    // Helper method for creating test user with ID
    private User new User(int id, String username, String passwordHash, String role) {
        User user = new User(username, passwordHash, role);
        user.setId(id);
        return user;
    }
}