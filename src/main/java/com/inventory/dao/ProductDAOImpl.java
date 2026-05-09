package com.inventory.dao;

import com.inventory.db.DBConnection;
import com.inventory.model.Product;
import com.inventory.model.exceptions.InventoryException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of ProductDAO.
 */
public class ProductDAOImpl implements ProductDAO {
    
    private final DBConnection dbConnection;
    
    public ProductDAOImpl() {
        this.dbConnection = DBConnection.getInstance();
    }
    
    public ProductDAOImpl(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }
    
    @Override
    public Product createProduct(Product product) throws InventoryException {
        if (!product.isValid()) {
            throw new InventoryException("Invalid product data");
        }
        
        String sql = "INSERT INTO products (name, category_id, price, quantity, supplier_id, created_at, updated_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, product.getName());
            pstmt.setInt(2, product.getCategoryId());
            pstmt.setBigDecimal(3, product.getPrice());
            pstmt.setInt(4, product.getQuantity());
            pstmt.setInt(5, product.getSupplierId());
            pstmt.setTimestamp(6, new java.sql.Timestamp(product.getCreatedAt().getTime()));
            pstmt.setTimestamp(7, new java.sql.Timestamp(product.getUpdatedAt().getTime()));
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new InventoryException("Creating product failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    product.setId(generatedKeys.getInt(1));
                } else {
                    throw new InventoryException("Creating product failed, no ID obtained.");
                }
            }
            
            return product;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to create product: " + e.getMessage(), e);
        }
    }
    
    @Override
    public Product getProductById(int id) throws InventoryException {
        String sql = "SELECT id, name, category_id, price, quantity, supplier_id, created_at, updated_at " +
                     "FROM products WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }
                return null;
            }
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get product by ID: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean updateProduct(Product product) throws InventoryException {
        if (!product.isValid()) {
            throw new InventoryException("Invalid product data");
        }
        
        String sql = "UPDATE products SET name = ?, category_id = ?, price = ?, quantity = ?, " +
                     "supplier_id = ?, updated_at = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, product.getName());
            pstmt.setInt(2, product.getCategoryId());
            pstmt.setBigDecimal(3, product.getPrice());
            pstmt.setInt(4, product.getQuantity());
            pstmt.setInt(5, product.getSupplierId());
            pstmt.setTimestamp(6, new java.sql.Timestamp(product.getUpdatedAt().getTime()));
            pstmt.setInt(7, product.getId());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to update product: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean deleteProduct(int id) throws InventoryException {
        String sql = "DELETE FROM products WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to delete product: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Product> getAllProducts() throws InventoryException {
        String sql = "SELECT id, name, category_id, price, quantity, supplier_id, created_at, updated_at " +
                     "FROM products ORDER BY name";
        List<Product> products = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
            
            return products;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get all products: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Product> getProductsByCategory(int categoryId) throws InventoryException {
        String sql = "SELECT id, name, category_id, price, quantity, supplier_id, created_at, updated_at " +
                     "FROM products WHERE category_id = ? ORDER BY name";
        List<Product> products = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, categoryId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
            
            return products;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get products by category: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Product> searchProductsByName(String name) throws InventoryException {
        String sql = "SELECT id, name, category_id, price, quantity, supplier_id, created_at, updated_at " +
                     "FROM products WHERE name LIKE ? ORDER BY name";
        List<Product> products = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + name + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
            
            return products;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to search products by name: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Product> getLowStockProducts(int threshold) throws InventoryException {
        String sql = "SELECT id, name, category_id, price, quantity, supplier_id, created_at, updated_at " +
                     "FROM products WHERE quantity <= ? ORDER BY quantity";
        List<Product> products = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, threshold);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
            
            return products;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get low stock products: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean updateStock(int productId, int quantityChange) throws InventoryException {
        String sql = "UPDATE products SET quantity = quantity + ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, quantityChange);
            pstmt.setInt(2, productId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to update stock: " + e.getMessage(), e);
        }
    }
    
    @Override
    public int getCurrentStock(int productId) throws InventoryException {
        String sql = "SELECT quantity FROM products WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, productId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("quantity");
                }
                return 0;
            }
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get current stock: " + e.getMessage(), e);
        }
    }
    
    @Override
    public double getTotalInventoryValue() throws InventoryException {
        String sql = "SELECT SUM(price * quantity) as total_value FROM products";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getDouble("total_value");
            }
            return 0.0;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get total inventory value: " + e.getMessage(), e);
        }
    }
    
    /**
     * Map ResultSet to Product object.
     * @param rs ResultSet containing product data
     * @return Product object
     * @throws SQLException if database error occurs
     */
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setCategoryId(rs.getInt("category_id"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setQuantity(rs.getInt("quantity"));
        product.setSupplierId(rs.getInt("supplier_id"));
        product.setCreatedAt(rs.getTimestamp("created_at"));
        product.setUpdatedAt(rs.getTimestamp("updated_at"));
        return product;
    }
}