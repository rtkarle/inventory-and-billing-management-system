package com.inventory.dao;

import com.inventory.db.DBConnection;
import com.inventory.model.Category;
import com.inventory.model.exceptions.InventoryException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of CategoryDAO.
 */
public class CategoryDAOImpl implements CategoryDAO {
    
    private final DBConnection dbConnection;
    
    public CategoryDAOImpl() {
        this.dbConnection = DBConnection.getInstance();
    }
    
    public CategoryDAOImpl(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }
    
    @Override
    public Category createCategory(Category category) throws InventoryException {
        if (!category.isValid()) {
            throw new InventoryException("Invalid category data");
        }
        
        String sql = "INSERT INTO categories (name) VALUES (?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, category.getName());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new InventoryException("Creating category failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    category.setId(generatedKeys.getInt(1));
                } else {
                    throw new InventoryException("Creating category failed, no ID obtained.");
                }
            }
            
            return category;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to create category: " + e.getMessage(), e);
        }
    }
    
    @Override
    public Category getCategoryById(int id) throws InventoryException {
        String sql = "SELECT id, name FROM categories WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCategory(rs);
                }
                return null;
            }
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get category by ID: " + e.getMessage(), e);
        }
    }
    
    @Override
    public Category getCategoryByName(String name) throws InventoryException {
        String sql = "SELECT id, name FROM categories WHERE name = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCategory(rs);
                }
                return null;
            }
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get category by name: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean updateCategory(Category category) throws InventoryException {
        if (!category.isValid()) {
            throw new InventoryException("Invalid category data");
        }
        
        String sql = "UPDATE categories SET name = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, category.getName());
            pstmt.setInt(2, category.getId());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to update category: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean deleteCategory(int id) throws InventoryException {
        String sql = "DELETE FROM categories WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to delete category: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Category> getAllCategories() throws InventoryException {
        String sql = "SELECT id, name FROM categories ORDER BY name";
        List<Category> categories = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
            
            return categories;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get all categories: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean hasProducts(int categoryId) throws InventoryException {
        String sql = "SELECT COUNT(*) FROM products WHERE category_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, categoryId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
                return false;
            }
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to check if category has products: " + e.getMessage(), e);
        }
    }
    
    @Override
    public int getCategoryCount() throws InventoryException {
        String sql = "SELECT COUNT(*) FROM categories";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get category count: " + e.getMessage(), e);
        }
    }
    
    /**
     * Map ResultSet to Category object.
     * @param rs ResultSet containing category data
     * @return Category object
     * @throws SQLException if database error occurs
     */
    private Category mapResultSetToCategory(ResultSet rs) throws SQLException {
        Category category = new Category();
        category.setId(rs.getInt("id"));
        category.setName(rs.getString("name"));
        return category;
    }
}