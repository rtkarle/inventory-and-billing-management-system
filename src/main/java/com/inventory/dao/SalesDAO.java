package com.inventory.dao;

import com.inventory.model.Sale;
import com.inventory.model.SaleItem;
import com.inventory.model.exceptions.InventoryException;
import java.util.Date;
import java.util.List;

/**
 * Data Access Object interface for Sales operations.
 */
public interface SalesDAO {
    
    /**
     * Create a new sale in the database.
     * @param sale Sale object to create
     * @return The created sale with generated ID
     * @throws InventoryException if operation fails
     */
    Sale createSale(Sale sale) throws InventoryException;
    
    /**
     * Get a sale by ID.
     * @param id Sale ID
     * @return Sale object if found, null otherwise
     * @throws InventoryException if operation fails
     */
    Sale getSaleById(int id) throws InventoryException;
    
    /**
     * Update an existing sale.
     * @param sale Sale object with updated information
     * @return true if update successful, false otherwise
     * @throws InventoryException if operation fails
     */
    boolean updateSale(Sale sale) throws InventoryException;
    
    /**
     * Delete a sale by ID.
     * @param id Sale ID
     * @return true if deletion successful, false otherwise
     * @throws InventoryException if operation fails
     */
    boolean deleteSale(int id) throws InventoryException;
    
    /**
     * Get all sales.
     * @return List of all sales
     * @throws InventoryException if operation fails
     */
    List<Sale> getAllSales() throws InventoryException;
    
    /**
     * Get sales by user ID.
     * @param userId User ID
     * @return List of sales by the user
     * @throws InventoryException if operation fails
     */
    List<Sale> getSalesByUser(int userId) throws InventoryException;
    
    /**
     * Get sales by date range.
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return List of sales within the date range
     * @throws InventoryException if operation fails
     */
    List<Sale> getSalesByDateRange(Date startDate, Date endDate) throws InventoryException;
    
    /**
     * Get today's sales.
     * @return List of sales made today
     * @throws InventoryException if operation fails
     */
    List<Sale> getTodaySales() throws InventoryException;
    
    /**
     * Get total sales amount for a date range.
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return Total sales amount
     * @throws InventoryException if operation fails
     */
    double getTotalSalesAmount(Date startDate, Date endDate) throws InventoryException;
    
    /**
     * Create a sale item in the database.
     * @param saleItem SaleItem object to create
     * @return The created sale item with generated ID
     * @throws InventoryException if operation fails
     */
    SaleItem createSaleItem(SaleItem saleItem) throws InventoryException;
    
    /**
     * Get sale items by sale ID.
     * @param saleId Sale ID
     * @return List of sale items for the sale
     * @throws InventoryException if operation fails
     */
    List<SaleItem> getSaleItemsBySaleId(int saleId) throws InventoryException;
    
    /**
     * Get top selling products.
     * @param limit Number of top products to return
     * @return List of product IDs and total quantities sold
     * @throws InventoryException if operation fails
     */
    List<Object[]> getTopSellingProducts(int limit) throws InventoryException;
    
    /**
     * Get daily sales summary.
     * @param date Date for summary
     * @return Array containing [date, total_sales, transaction_count]
     * @throws InventoryException if operation fails
     */
    Object[] getDailySalesSummary(Date date) throws InventoryException;
}