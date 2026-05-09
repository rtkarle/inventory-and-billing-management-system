package com.inventory.dao;

import com.inventory.model.User;
import com.inventory.model.exceptions.InventoryException;
import java.util.List;

/**
 * Data Access Object interface for User operations.
 */
public interface UserDAO {
    
    /**
     * Create a new user in the database.
     * @param user User object to create
     * @return The created user with generated ID
     * @throws InventoryException if operation fails
     */
    User createUser(User user) throws InventoryException;
    
    /**
     * Get a user by ID.
     * @param id User ID
     * @return User object if found, null otherwise
     * @throws InventoryException if operation fails
     */
    User getUserById(int id) throws InventoryException;
    
    /**
     * Get a user by username.
     * @param username Username
     * @return User object if found, null otherwise
     * @throws InventoryException if operation fails
     */
    User getUserByUsername(String username) throws InventoryException;
    
    /**
     * Update an existing user.
     * @param user User object with updated information
     * @return true if update successful, false otherwise
     * @throws InventoryException if operation fails
     */
    boolean updateUser(User user) throws InventoryException;
    
    /**
     * Delete a user by ID.
     * @param id User ID
     * @return true if deletion successful, false otherwise
     * @throws InventoryException if operation fails
     */
    boolean deleteUser(int id) throws InventoryException;
    
    /**
     * Get all users.
     * @return List of all users
     * @throws InventoryException if operation fails
     */
    List<User> getAllUsers() throws InventoryException;
    
    /**
     * Update user's last login timestamp.
     * @param userId User ID
     * @return true if update successful, false otherwise
     * @throws InventoryException if operation fails
     */
    boolean updateLastLogin(int userId) throws InventoryException;
    
    /**
     * Change user's password.
     * @param userId User ID
     * @param newPasswordHash New password hash
     * @return true if password change successful, false otherwise
     * @throws InventoryException if operation fails
     */
    boolean changePassword(int userId, String newPasswordHash) throws InventoryException;
    
    /**
     * Check if username already exists.
     * @param username Username to check
     * @return true if username exists, false otherwise
     * @throws InventoryException if operation fails
     */
    boolean usernameExists(String username) throws InventoryException;
}