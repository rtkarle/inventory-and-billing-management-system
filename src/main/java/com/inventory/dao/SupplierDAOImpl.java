package com.inventory.dao;

import com.inventory.db.DBConnection;
import com.inventory.model.Supplier;
import com.inventory.model.exceptions.InventoryException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of SupplierDAO.
 */
public class SupplierDAOImpl implements SupplierDAO {
    
    private final DBConnection dbConnection;
    
    public SupplierDAOImpl() {
        this.dbConnection = DBConnection.getInstance();
    }
    
    public SupplierDAOImpl(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }
    
    @Override
    public Supplier createSupplier(Supplier supplier) throws InventoryException {
        if (!supplier.isValid()) {
            throw new InventoryException("Invalid supplier data");
        }
        
        String sql = "INSERT INTO suppliers (name, contact) VALUES (?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, supplier.getName());
            pstmt.setString(2, supplier.getContact());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new InventoryException("Creating supplier failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    supplier.setId(generatedKeys.getInt(1));
                } else {
                    throw new InventoryException("Creating supplier failed, no ID obtained.");
                }
            }
            
            return supplier;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to create supplier: " + e.getMessage(), e);
        }
    }
    
    @Override
    public Supplier getSupplierById(int id) throws InventoryException {
        String sql = "SELECT id, name, contact FROM suppliers WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSupplier(rs);
                }
                return null;
            }
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get supplier by ID: " + e.getMessage(), e);
        }
    }
    
    @Override
    public Supplier getSupplierByName(String name) throws InventoryException {
        String sql = "SELECT id, name, contact FROM suppliers WHERE name = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, name);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToSupplier(rs);
                }
                return null;
            }
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get supplier by name: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean updateSupplier(Supplier supplier) throws InventoryException {
        if (!supplier.isValid()) {
            throw new InventoryException("Invalid supplier data");
        }
        
        String sql = "UPDATE suppliers SET name = ?, contact = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, supplier.getName());
            pstmt.setString(2, supplier.getContact());
            pstmt.setInt(3, supplier.getId());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to update supplier: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean deleteSupplier(int id) throws InventoryException {
        String sql = "DELETE FROM suppliers WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to delete supplier: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Supplier> getAllSuppliers() throws InventoryException {
        String sql = "SELECT id, name, contact FROM suppliers ORDER BY name";
        List<Supplier> suppliers = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                suppliers.add(mapResultSetToSupplier(rs));
            }
            
            return suppliers;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get all suppliers: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Supplier> searchSuppliersByName(String name) throws InventoryException {
        String sql = "SELECT id, name, contact FROM suppliers WHERE name LIKE ? ORDER BY name";
        List<Supplier> suppliers = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + name + "%");
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    suppliers.add(mapResultSetToSupplier(rs));
                }
            }
            
            return suppliers;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to search suppliers by name: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Supplier> getSuppliersWithLowStockProducts(int threshold) throws InventoryException {
        String sql = "SELECT DISTINCT s.id, s.name, s.contact " +
                     "FROM suppliers s " +
                     "JOIN products p ON s.id = p.supplier_id " +
                     "WHERE p.quantity <= ? " +
                     "ORDER BY s.name";
        List<Supplier> suppliers = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, threshold);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    suppliers.add(mapResultSetToSupplier(rs));
                }
            }
            
            return suppliers;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get suppliers with low stock products: " + e.getMessage(), e);
        }
    }
    
    @Override
    public int getProductCountBySupplier(int supplierId) throws InventoryException {
        String sql = "SELECT COUNT(*) FROM products WHERE supplier_id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, supplierId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get product count by supplier: " + e.getMessage(), e);
        }
    }
    
    /**
     * Map ResultSet to Supplier object.
     * @param rs ResultSet containing supplier data
     * @return Supplier object
     * @throws SQLException if database error occurs
     */
    private Supplier mapResultSetToSupplier(ResultSet rs) throws SQLException {
        Supplier supplier = new Supplier();
        supplier.setId(rs.getInt("id"));
        supplier.setName(rs.getString("name"));
        supplier.setContact(rs.getString("contact"));
        return supplier;
    }
}