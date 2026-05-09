package com.inventory.service;

import com.inventory.dao.UserDAO;
import com.inventory.model.User;
import com.inventory.model.exceptions.AuthenticationException;
import com.inventory.model.exceptions.InventoryException;
import com.inventory.model.exceptions.ValidationException;
import org.mindrot.jbcrypt.BCrypt;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementation of Authentication Service with BCrypt password hashing,
 * role-based permission checking, and session management.
 */
public class AuthServiceImpl implements AuthService {
    
    private final UserDAO userDAO;
    private static final int BCRYPT_WORK_FACTOR = 12;
    private static final long SESSION_TIMEOUT_MS = 30 * 60 * 1000; // 30 minutes
    
    // Permission maps for different roles
    private static final Map<String, List<String>> ROLE_PERMISSIONS = new HashMap<>();
    
    static {
        // Admin permissions
        List<String> adminPermissions = new ArrayList<>();
        adminPermissions.add("user.create");
        adminPermissions.add("user.edit");
        adminPermissions.add("user.delete");
        adminPermissions.add("user.view");
        adminPermissions.add("product.create");
        adminPermissions.add("product.edit");
        adminPermissions.add("product.delete");
        adminPermissions.add("product.view");
        adminPermissions.add("sale.process");
        adminPermissions.add("sale.view");
        adminPermissions.add("sale.delete");
        adminPermissions.add("report.generate");
        adminPermissions.add("report.view");
        adminPermissions.add("inventory.manage");
        adminPermissions.add("system.config");
        ROLE_PERMISSIONS.put("ADMIN", adminPermissions);
        
        // Staff permissions
        List<String> staffPermissions = new ArrayList<>();
        staffPermissions.add("product.view");
        staffPermissions.add("sale.process");
        staffPermissions.add("sale.view");
        staffPermissions.add("report.view");
        ROLE_PERMISSIONS.put("STAFF", staffPermissions);
    }
    
    /**
     * Constructor with dependency injection.
     * 
     * @param userDAO UserDAO implementation
     */
    public AuthServiceImpl(UserDAO userDAO) {
        this.userDAO = userDAO;
    }
    
    @Override
    public User authenticate(String username, String password) throws AuthenticationException, ValidationException {
        // Validate inputs
        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("Username cannot be empty");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("Password cannot be empty");
        }
        
        try {
            // Get user by username
            User user = userDAO.getUserByUsername(username);
            if (user == null) {
                throw new AuthenticationException("Invalid username or password");
            }
            
            // Verify password
            if (!verifyPassword(password, user.getPasswordHash())) {
                throw new AuthenticationException("Invalid username or password");
            }
            
            // Update last login
            user.updateLastLogin();
            userDAO.updateLastLogin(user.getId());
            
            return user;
            
        } catch (InventoryException e) {
            throw new AuthenticationException("Authentication failed: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean hasPermission(User user, String permission) throws ValidationException {
        if (user == null) {
            throw new ValidationException("User cannot be null");
        }
        if (permission == null || permission.trim().isEmpty()) {
            throw new ValidationException("Permission cannot be empty");
        }
        
        if (!user.isValid()) {
            throw new ValidationException("Invalid user object");
        }
        
        List<String> permissions = ROLE_PERMISSIONS.get(user.getRole());
        return permissions != null && permissions.contains(permission);
    }
    
    @Override
    public boolean changePassword(User user, String oldPassword, String newPassword) 
            throws AuthenticationException, ValidationException {
        
        // Validate inputs
        if (user == null) {
            throw new ValidationException("User cannot be null");
        }
        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            throw new ValidationException("Old password cannot be empty");
        }
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new ValidationException("New password cannot be empty");
        }
        
        // Validate password strength
        validatePasswordStrength(newPassword);
        
        try {
            // Verify old password
            User dbUser = userDAO.getUserById(user.getId());
            if (dbUser == null) {
                throw new AuthenticationException("User not found");
            }
            
            if (!verifyPassword(oldPassword, dbUser.getPasswordHash())) {
                throw new AuthenticationException("Old password is incorrect");
            }
            
            // Hash new password
            String newPasswordHash = hashPassword(newPassword);
            
            // Update password in database
            return userDAO.changePassword(user.getId(), newPasswordHash);
            
        } catch (InventoryException e) {
            throw new AuthenticationException("Password change failed: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<String> getUserPermissions(User user) throws ValidationException {
        if (user == null) {
            throw new ValidationException("User cannot be null");
        }
        
        if (!user.isValid()) {
            throw new ValidationException("Invalid user object");
        }
        
        List<String> permissions = ROLE_PERMISSIONS.get(user.getRole());
        return permissions != null ? new ArrayList<>(permissions) : new ArrayList<>();
    }
    
    @Override
    public boolean isAdmin(User user) throws ValidationException {
        if (user == null) {
            throw new ValidationException("User cannot be null");
        }
        
        return user.isAdmin();
    }
    
    @Override
    public boolean isStaff(User user) throws ValidationException {
        if (user == null) {
            throw new ValidationException("User cannot be null");
        }
        
        return user.isStaff();
    }
    
    @Override
    public User createUser(User adminUser, User newUser, String password) 
            throws AuthenticationException, ValidationException {
        
        // Check if admin user has permission
        if (!hasPermission(adminUser, "user.create")) {
            throw new AuthenticationException("Admin user does not have permission to create users");
        }
        
        // Validate new user
        if (newUser == null) {
            throw new ValidationException("New user cannot be null");
        }
        
        if (!newUser.validateUsername()) {
            throw new ValidationException("Invalid username format");
        }
        
        // Validate password
        validatePasswordStrength(password);
        
        try {
            // Check if username already exists
            if (userDAO.usernameExists(newUser.getUsername())) {
                throw new ValidationException("Username already exists");
            }
            
            // Hash password
            String passwordHash = hashPassword(password);
            newUser.setPasswordHash(passwordHash);
            
            // Set creation timestamp
            newUser.setCreatedAt(new Date());
            
            // Create user in database
            return userDAO.createUser(newUser);
            
        } catch (InventoryException e) {
            throw new AuthenticationException("Failed to create user: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean updateLastLogin(int userId) throws ValidationException {
        if (userId <= 0) {
            throw new ValidationException("Invalid user ID");
        }
        
        try {
            return userDAO.updateLastLogin(userId);
        } catch (InventoryException e) {
            throw new ValidationException("Failed to update last login: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean validatePasswordStrength(String password) throws ValidationException {
        if (password == null || password.trim().isEmpty()) {
            throw new ValidationException("Password cannot be empty");
        }
        
        // Minimum 8 characters
        if (password.length() < 8) {
            throw new ValidationException("Password must be at least 8 characters long");
        }
        
        // At least one uppercase letter
        if (!password.matches(".*[A-Z].*")) {
            throw new ValidationException("Password must contain at least one uppercase letter");
        }
        
        // At least one lowercase letter
        if (!password.matches(".*[a-z].*")) {
            throw new ValidationException("Password must contain at least one lowercase letter");
        }
        
        // At least one digit
        if (!password.matches(".*\\d.*")) {
            throw new ValidationException("Password must contain at least one digit");
        }
        
        // At least one special character
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*")) {
            throw new ValidationException("Password must contain at least one special character");
        }
        
        return true;
    }
    
    @Override
    public String hashPassword(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(BCRYPT_WORK_FACTOR));
    }
    
    @Override
    public boolean verifyPassword(String password, String hash) {
        try {
            return BCrypt.checkpw(password, hash);
        } catch (Exception e) {
            // If hash verification fails (e.g., invalid hash format)
            return false;
        }
    }
    
    @Override
    public boolean isSessionValid(User user, long lastActivityTime) {
        if (user == null) {
            return false;
        }
        
        long currentTime = System.currentTimeMillis();
        long elapsedTime = currentTime - lastActivityTime;
        
        return elapsedTime <= SESSION_TIMEOUT_MS;
    }
    
    @Override
    public long getSessionTimeout() {
        return SESSION_TIMEOUT_MS;
    }
    
    /**
     * Get the BCrypt work factor used for password hashing.
     * 
     * @return BCrypt work factor
     */
    public int getBcryptWorkFactor() {
        return BCRYPT_WORK_FACTOR;
    }
}