package com.inventory.dao;

import com.inventory.db.DBConnection;
import com.inventory.model.User;
import com.inventory.model.exceptions.InventoryException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of UserDAO.
 */
public class UserDAOImpl implements UserDAO {
    
    private final DBConnection dbConnection;
    
    public UserDAOImpl() {
        this.dbConnection = DBConnection.getInstance();
    }
    
    public UserDAOImpl(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }
    
    @Override
    public User createUser(User user) throws InventoryException {
        if (!user.isValid()) {
            throw new InventoryException("Invalid user data");
        }
        
        String sql = "INSERT INTO users (username, password_hash, role, created_at) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPasswordHash());
            pstmt.setString(3, user.getRole());
            pstmt.setTimestamp(4, new java.sql.Timestamp(user.getCreatedAt().getTime()));
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new InventoryException("Creating user failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    user.setId(generatedKeys.getInt(1));
                } else {
                    throw new InventoryException("Creating user failed, no ID obtained.");
                }
            }
            
            return user;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to create user: " + e.getMessage(), e);
        }
    }
    
    @Override
    public User getUserById(int id) throws InventoryException {
        String sql = "SELECT id, username, password_hash, role, created_at, last_login FROM users WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
                return null;
            }
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get user by ID: " + e.getMessage(), e);
        }
    }
    
    @Override
    public User getUserByUsername(String username) throws InventoryException {
        String sql = "SELECT id, username, password_hash, role, created_at, last_login FROM users WHERE username = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToUser(rs);
                }
                return null;
            }
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get user by username: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean updateUser(User user) throws InventoryException {
        if (!user.isValid()) {
            throw new InventoryException("Invalid user data");
        }
        
        String sql = "UPDATE users SET username = ?, password_hash = ?, role = ?, last_login = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, user.getPasswordHash());
            pstmt.setString(3, user.getRole());
            
            if (user.getLastLogin() != null) {
                pstmt.setTimestamp(4, new java.sql.Timestamp(user.getLastLogin().getTime()));
            } else {
                pstmt.setNull(4, java.sql.Types.TIMESTAMP);
            }
            
            pstmt.setInt(5, user.getId());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to update user: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean deleteUser(int id) throws InventoryException {
        String sql = "DELETE FROM users WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to delete user: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<User> getAllUsers() throws InventoryException {
        String sql = "SELECT id, username, password_hash, role, created_at, last_login FROM users ORDER BY username";
        List<User> users = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            
            return users;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get all users: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean updateLastLogin(int userId) throws InventoryException {
        String sql = "UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to update last login: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean changePassword(int userId, String newPasswordHash) throws InventoryException {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, newPasswordHash);
            pstmt.setInt(2, userId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to change password: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean usernameExists(String username) throws InventoryException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to check username existence: " + e.getMessage(), e);
        }
    }
    
    /**
     * Map ResultSet to User object.
     * @param rs ResultSet containing user data
     * @return User object
     * @throws SQLException if database error occurs
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setRole(rs.getString("role"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setLastLogin(rs.getTimestamp("last_login"));
        return user;
    }
}