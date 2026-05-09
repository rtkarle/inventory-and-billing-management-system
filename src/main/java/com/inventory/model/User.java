package com.inventory.model;

import java.util.Date;
import java.util.Objects;

/**
 * User model representing system users with authentication and role information.
 */
public class User {
    private int id;
    private String username;
    private String passwordHash;
    private String role; // "ADMIN" or "STAFF"
    private Date createdAt;
    private Date lastLogin;
    
    // Constructors
    public User() {
        this.createdAt = new Date();
    }
    
    public User(String username, String passwordHash, String role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.createdAt = new Date();
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public Date getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    public Date getLastLogin() {
        return lastLogin;
    }
    
    public void setLastLogin(Date lastLogin) {
        this.lastLogin = lastLogin;
    }
    
    // Validation methods
    public boolean isValid() {
        return validateUsername() && validatePasswordHash() && validateRole();
    }
    
    public boolean validateUsername() {
        return username != null && username.length() >= 3 && username.length() <= 50 
               && username.matches("^[a-zA-Z0-9_]+$");
    }
    
    public boolean validatePasswordHash() {
        return passwordHash != null && passwordHash.length() >= 60; // BCrypt hash length
    }
    
    public boolean validateRole() {
        return role != null && (role.equals("ADMIN") || role.equals("STAFF"));
    }
    
    // Business methods
    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
    
    public boolean isStaff() {
        return "STAFF".equals(role);
    }
    
    public void updateLastLogin() {
        this.lastLogin = new Date();
    }
    
    // toString, equals, hashCode
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", role='" + role + '\'' +
                ", createdAt=" + createdAt +
                ", lastLogin=" + lastLogin +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id == user.id && 
               Objects.equals(username, user.username) && 
               Objects.equals(role, user.role);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, username, role);
    }
}