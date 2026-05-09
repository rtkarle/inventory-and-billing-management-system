package com.inventory.service;

import com.inventory.model.User;
import com.inventory.model.exceptions.AuthenticationException;
import com.inventory.model.exceptions.ValidationException;
import java.util.List;

/**
 * Authentication Service interface for user authentication, authorization, and session management.
 * Provides methods for user authentication, permission checking, password management, and role-based access control.
 */
public interface AuthService {
    
    /**
     * Authenticate a user with username and password.
     * 
     * @param username The username
     * @param password The plain text password
     * @return Authenticated User object
     * @throws AuthenticationException if authentication fails
     * @throws ValidationException if input validation fails
     */
    User authenticate(String username, String password) throws AuthenticationException, ValidationException;
    
    /**
     * Check if a user has a specific permission.
     * 
     * @param user The user to check
     * @param permission The permission to check (e.g., "product.create", "sale.process")
     * @return true if user has permission, false otherwise
     * @throws ValidationException if input validation fails
     */
    boolean hasPermission(User user, String permission) throws ValidationException;
    
    /**
     * Change user's password.
     * 
     * @param user The user changing password
     * @param oldPassword The current password
     * @param newPassword The new password
     * @return true if password change successful
     * @throws AuthenticationException if old password is incorrect
     * @throws ValidationException if new password validation fails
     */
    boolean changePassword(User user, String oldPassword, String newPassword) 
            throws AuthenticationException, ValidationException;
    
    /**
     * Get all permissions for a user based on their role.
     * 
     * @param user The user
     * @return List of permission strings
     * @throws ValidationException if input validation fails
     */
    List<String> getUserPermissions(User user) throws ValidationException;
    
    /**
     * Check if user has admin role.
     * 
     * @param user The user to check
     * @return true if user is ADMIN, false otherwise
     * @throws ValidationException if input validation fails
     */
    boolean isAdmin(User user) throws ValidationException;
    
    /**
     * Check if user has staff role.
     * 
     * @param user The user to check
     * @return true if user is STAFF, false otherwise
     * @throws ValidationException if input validation fails
     */
    boolean isStaff(User user) throws ValidationException;
    
    /**
     * Create a new user (admin only).
     * 
     * @param adminUser The admin user creating the new user
     * @param newUser The new user to create
     * @param password The plain text password for the new user
     * @return Created User object
     * @throws AuthenticationException if admin user doesn't have permission
     * @throws ValidationException if input validation fails
     */
    User createUser(User adminUser, User newUser, String password) 
            throws AuthenticationException, ValidationException;
    
    /**
     * Update user's last login timestamp.
     * 
     * @param userId The user ID
     * @return true if update successful
     * @throws ValidationException if input validation fails
     */
    boolean updateLastLogin(int userId) throws ValidationException;
    
    /**
     * Validate password strength.
     * 
     * @param password The password to validate
     * @return true if password meets strength requirements
     * @throws ValidationException if password doesn't meet requirements
     */
    boolean validatePasswordStrength(String password) throws ValidationException;
    
    /**
     * Hash a password using BCrypt.
     * 
     * @param password The plain text password
     * @return BCrypt hashed password
     */
    String hashPassword(String password);
    
    /**
     * Verify a password against a hash.
     * 
     * @param password The plain text password
     * @param hash The BCrypt hash
     * @return true if password matches hash
     */
    boolean verifyPassword(String password, String hash);
    
    /**
     * Check if user session is still valid (within timeout period).
     * 
     * @param user The user
     * @param lastActivityTime Timestamp of last activity
     * @return true if session is still valid, false if expired
     */
    boolean isSessionValid(User user, long lastActivityTime);
    
    /**
     * Get session timeout in milliseconds (30 minutes).
     * 
     * @return Session timeout in milliseconds
     */
    long getSessionTimeout();
}