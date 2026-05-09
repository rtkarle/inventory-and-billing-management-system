package com.inventory.dao;

import com.inventory.db.DBConnection;
import com.inventory.model.Sale;
import com.inventory.model.SaleItem;
import com.inventory.model.exceptions.InventoryException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * JDBC implementation of SalesDAO.
 */
public class SalesDAOImpl implements SalesDAO {
    
    private final DBConnection dbConnection;
    
    public SalesDAOImpl() {
        this.dbConnection = DBConnection.getInstance();
    }
    
    public SalesDAOImpl(DBConnection dbConnection) {
        this.dbConnection = dbConnection;
    }
    
    @Override
    public Sale createSale(Sale sale) throws InventoryException {
        if (!sale.isValid()) {
            throw new InventoryException("Invalid sale data");
        }
        
        String sql = "INSERT INTO sales (user_id, total_amount, sale_date, bill_number) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, sale.getUserId());
            pstmt.setBigDecimal(2, sale.getTotalAmount());
            pstmt.setTimestamp(3, new java.sql.Timestamp(sale.getSaleDate().getTime()));
            pstmt.setString(4, sale.getBillNumber());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new InventoryException("Creating sale failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    sale.setId(generatedKeys.getInt(1));
                } else {
                    throw new InventoryException("Creating sale failed, no ID obtained.");
                }
            }
            
            return sale;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to create sale: " + e.getMessage(), e);
        }
    }
    
    @Override
    public Sale getSaleById(int id) throws InventoryException {
        String sql = "SELECT id, user_id, total_amount, sale_date, bill_number FROM sales WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Sale sale = mapResultSetToSale(rs);
                    sale.setItems(getSaleItemsBySaleId(id));
                    return sale;
                }
                return null;
            }
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get sale by ID: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean updateSale(Sale sale) throws InventoryException {
        if (!sale.isValid()) {
            throw new InventoryException("Invalid sale data");
        }
        
        String sql = "UPDATE sales SET user_id = ?, total_amount = ?, sale_date = ?, bill_number = ? WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, sale.getUserId());
            pstmt.setBigDecimal(2, sale.getTotalAmount());
            pstmt.setTimestamp(3, new java.sql.Timestamp(sale.getSaleDate().getTime()));
            pstmt.setString(4, sale.getBillNumber());
            pstmt.setInt(5, sale.getId());
            
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to update sale: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean deleteSale(int id) throws InventoryException {
        // First delete sale items
        String deleteItemsSql = "DELETE FROM sales_details WHERE sale_id = ?";
        String deleteSaleSql = "DELETE FROM sales WHERE id = ?";
        
        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);
            
            try (PreparedStatement pstmtItems = conn.prepareStatement(deleteItemsSql)) {
                pstmtItems.setInt(1, id);
                pstmtItems.executeUpdate();
            }
            
            try (PreparedStatement pstmtSale = conn.prepareStatement(deleteSaleSql)) {
                pstmtSale.setInt(1, id);
                int affectedRows = pstmtSale.executeUpdate();
                
                if (affectedRows > 0) {
                    conn.commit();
                    return true;
                } else {
                    conn.rollback();
                    return false;
                }
            }
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to delete sale: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Sale> getAllSales() throws InventoryException {
        String sql = "SELECT id, user_id, total_amount, sale_date, bill_number FROM sales ORDER BY sale_date DESC";
        List<Sale> sales = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Sale sale = mapResultSetToSale(rs);
                sale.setItems(getSaleItemsBySaleId(sale.getId()));
                sales.add(sale);
            }
            
            return sales;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get all sales: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Sale> getSalesByUser(int userId) throws InventoryException {
        String sql = "SELECT id, user_id, total_amount, sale_date, bill_number FROM sales WHERE user_id = ? ORDER BY sale_date DESC";
        List<Sale> sales = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Sale sale = mapResultSetToSale(rs);
                    sale.setItems(getSaleItemsBySaleId(sale.getId()));
                    sales.add(sale);
                }
            }
            
            return sales;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get sales by user: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Sale> getSalesByDateRange(Date startDate, Date endDate) throws InventoryException {
        String sql = "SELECT id, user_id, total_amount, sale_date, bill_number FROM sales " +
                     "WHERE sale_date >= ? AND sale_date <= ? ORDER BY sale_date DESC";
        List<Sale> sales = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setTimestamp(1, new java.sql.Timestamp(startDate.getTime()));
            pstmt.setTimestamp(2, new java.sql.Timestamp(endDate.getTime()));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Sale sale = mapResultSetToSale(rs);
                    sale.setItems(getSaleItemsBySaleId(sale.getId()));
                    sales.add(sale);
                }
            }
            
            return sales;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get sales by date range: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Sale> getTodaySales() throws InventoryException {
        String sql = "SELECT id, user_id, total_amount, sale_date, bill_number FROM sales " +
                     "WHERE DATE(sale_date) = CURDATE() ORDER BY sale_date DESC";
        List<Sale> sales = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                Sale sale = mapResultSetToSale(rs);
                sale.setItems(getSaleItemsBySaleId(sale.getId()));
                sales.add(sale);
            }
            
            return sales;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get today's sales: " + e.getMessage(), e);
        }
    }
    
    @Override
    public double getTotalSalesAmount(Date startDate, Date endDate) throws InventoryException {
        String sql = "SELECT SUM(total_amount) as total FROM sales WHERE sale_date >= ? AND sale_date <= ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setTimestamp(1, new java.sql.Timestamp(startDate.getTime()));
            pstmt.setTimestamp(2, new java.sql.Timestamp(endDate.getTime()));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
                return 0.0;
            }
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get total sales amount: " + e.getMessage(), e);
        }
    }
    
    @Override
    public SaleItem createSaleItem(SaleItem saleItem) throws InventoryException {
        if (!saleItem.isValid()) {
            throw new InventoryException("Invalid sale item data");
        }
        
        String sql = "INSERT INTO sales_details (sale_id, product_id, quantity, price, subtotal) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, saleItem.getSaleId());
            pstmt.setInt(2, saleItem.getProductId());
            pstmt.setInt(3, saleItem.getQuantity());
            pstmt.setBigDecimal(4, saleItem.getPrice());
            pstmt.setBigDecimal(5, saleItem.getSubtotal());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows == 0) {
                throw new InventoryException("Creating sale item failed, no rows affected.");
            }
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    saleItem.setId(generatedKeys.getInt(1));
                } else {
                    throw new InventoryException("Creating sale item failed, no ID obtained.");
                }
            }
            
            return saleItem;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to create sale item: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<SaleItem> getSaleItemsBySaleId(int saleId) throws InventoryException {
        String sql = "SELECT id, sale_id, product_id, quantity, price, subtotal FROM sales_details WHERE sale_id = ?";
        List<SaleItem> saleItems = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, saleId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    saleItems.add(mapResultSetToSaleItem(rs));
                }
            }
            
            return saleItems;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get sale items by sale ID: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Object[]> getTopSellingProducts(int limit) throws InventoryException {
        String sql = "SELECT product_id, SUM(quantity) as total_sold " +
                     "FROM sales_details " +
                     "GROUP BY product_id " +
                     "ORDER BY total_sold DESC " +
                     "LIMIT ?";
        List<Object[]> topProducts = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, limit);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Object[] productData = new Object[2];
                    productData[0] = rs.getInt("product_id");
                    productData[1] = rs.getInt("total_sold");
                    topProducts.add(productData);
                }
            }
            
            return topProducts;
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get top selling products: " + e.getMessage(), e);
        }
    }
    
    @Override
    public Object[] getDailySalesSummary(Date date) throws InventoryException {
        String sql = "SELECT DATE(sale_date) as sale_date, COUNT(*) as transaction_count, SUM(total_amount) as total_sales " +
                     "FROM sales WHERE DATE(sale_date) = ? GROUP BY DATE(sale_date)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDate(1, new java.sql.Date(date.getTime()));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Object[] summary = new Object[3];
                    summary[0] = rs.getDate("sale_date");
                    summary[1] = rs.getInt("transaction_count");
                    summary[2] = rs.getDouble("total_sales");
                    return summary;
                }
                return new Object[]{date, 0, 0.0};
            }
            
        } catch (SQLException e) {
            throw new InventoryException("Failed to get daily sales summary: " + e.getMessage(), e);
        }
    }
    
    /**
     * Map ResultSet to Sale object.
     * @param rs ResultSet containing sale data
     * @return Sale object
     * @throws SQLException if database error occurs
     */
    private Sale mapResultSetToSale(ResultSet rs) throws SQLException {
        Sale sale = new Sale();
        sale.setId(rs.getInt("id"));
        sale.setUserId(rs.getInt("user_id"));
        sale.setTotalAmount(rs.getBigDecimal("total_amount"));
        sale.setSaleDate(rs.getTimestamp("sale_date"));
        sale.setBillNumber(rs.getString("bill_number"));
        return sale;
    }
    
    /**
     * Map ResultSet to SaleItem object.
     * @param rs ResultSet containing sale item data
     * @return SaleItem object
     * @throws SQLException if database error occurs
     */
    private SaleItem mapResultSetToSaleItem(ResultSet rs) throws SQLException {
        SaleItem saleItem = new SaleItem();
        saleItem.setId(rs.getInt("id"));
        saleItem.setSaleId(rs.getInt("sale_id"));
        saleItem.setProductId(rs.getInt("product_id"));
        saleItem.setQuantity(rs.getInt("quantity"));
        saleItem.setPrice(rs.getBigDecimal("price"));
        saleItem.setSubtotal(rs.getBigDecimal("subtotal"));
        return saleItem;
    }
}