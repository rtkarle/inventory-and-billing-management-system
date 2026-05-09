package com.inventory.service;

import com.inventory.model.Sale;
import com.inventory.model.SaleItem;
import com.inventory.model.exceptions.InsufficientStockException;
import com.inventory.model.exceptions.SaleNotFoundException;
import com.inventory.model.exceptions.ValidationException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Sales Service interface for sale creation, bill generation, reporting,
 * and transaction management with atomic processing.
 */
public interface SalesService {
    
    /**
     * Create a new sale transaction.
     * 
     * @param userId User ID processing the sale
     * @param items Map of product IDs to quantities
     * @param paymentAmount Amount paid by customer
     * @return Created Sale object with bill number
     * @throws InsufficientStockException if any product has insufficient stock
     * @throws ValidationException if input validation fails
     */
    Sale createSale(int userId, Map<Integer, Integer> items, BigDecimal paymentAmount) 
            throws InsufficientStockException, ValidationException;
    
    /**
     * Get sale by ID.
     * 
     * @param saleId Sale ID
     * @return Sale object with items
     * @throws SaleNotFoundException if sale not found
     */
    Sale getSaleById(int saleId) throws SaleNotFoundException;
    
    /**
     * Get sale by bill number.
     * 
     * @param billNumber Bill number (format: BILL-YYYYMMDD-XXXX)
     * @return Sale object with items
     * @throws SaleNotFoundException if sale not found
     */
    Sale getSaleByBillNumber(String billNumber) throws SaleNotFoundException;
    
    /**
     * Get all sales.
     * 
     * @return List of all sales
     */
    List<Sale> getAllSales();
    
    /**
     * Get sales by user ID.
     * 
     * @param userId User ID
     * @return List of sales by the user
     */
    List<Sale> getSalesByUser(int userId);
    
    /**
     * Get sales within date range.
     * 
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return List of sales within date range
     */
    List<Sale> getSalesByDateRange(Date startDate, Date endDate);
    
    /**
     * Get today's sales.
     * 
     * @return List of sales made today
     */
    List<Sale> getTodaySales();
    
    /**
     * Generate bill number in format: BILL-YYYYMMDD-XXXX.
     * 
     * @return Generated bill number
     */
    String generateBillNumber();
    
    /**
     * Calculate change due for a payment.
     * 
     * @param totalAmount Total sale amount
     * @param paymentAmount Amount paid by customer
     * @return Change due (negative if payment insufficient)
     * @throws ValidationException if amounts are invalid
     */
    BigDecimal calculateChange(BigDecimal totalAmount, BigDecimal paymentAmount) throws ValidationException;
    
    /**
     * Get total sales amount for a date range.
     * 
     * @param startDate Start date (inclusive)
     * @param endDate End date (inclusive)
     * @return Total sales amount
     */
    BigDecimal getTotalSalesAmount(Date startDate, Date endDate);
    
    /**
     * Get daily sales summary.
     * 
     * @param date Date for summary
     * @return Array containing [date, total_sales, transaction_count]
     */
    Object[] getDailySalesSummary(Date date);
    
    /**
     * Get monthly sales summary.
     * 
     * @param year Year
     * @param month Month (1-12)
     * @return Array containing [year, month, total_sales, transaction_count]
     */
    Object[] getMonthlySalesSummary(int year, int month);
    
    /**
     * Get top selling products.
     * 
     * @param limit Number of top products to return
     * @return List of arrays containing [productId, totalQuantitySold]
     */
    List<Object[]> getTopSellingProducts(int limit);
    
    /**
     * Get sales items for a sale.
     * 
     * @param saleId Sale ID
     * @return List of sale items
     * @throws SaleNotFoundException if sale not found
     */
    List<SaleItem> getSaleItems(int saleId) throws SaleNotFoundException;
    
    /**
     * Process refund for a sale.
     * 
     * @param saleId Sale ID to refund
     * @param reason Refund reason
     * @return true if refund successful
     * @throws SaleNotFoundException if sale not found
     * @throws ValidationException if refund validation fails
     */
    boolean processRefund(int saleId, String reason) throws SaleNotFoundException, ValidationException;
    
    /**
     * Validate sale items before processing.
     * 
     * @param items Map of product IDs to quantities
     * @return true if all items are valid
     * @throws InsufficientStockException if any product has insufficient stock
     * @throws ValidationException if input validation fails
     */
    boolean validateSaleItems(Map<Integer, Integer> items) 
            throws InsufficientStockException, ValidationException;
    
    /**
     * Get sales count.
     * 
     * @return Total number of sales
     */
    int getSalesCount();
    
    /**
     * Get average sale amount.
     * 
     * @return Average sale amount
     */
    BigDecimal getAverageSaleAmount();
    
    /**
     * Get sales statistics for dashboard.
     * 
     * @return Map containing various sales statistics
     */
    Map<String, Object> getSalesStatistics();
    
    /**
     * Export sale details to text file.
     * 
     * @param saleId Sale ID
     * @param filePath File path to export to
     * @return true if export successful
     * @throws SaleNotFoundException if sale not found
     */
    boolean exportSaleToFile(int saleId, String filePath) throws SaleNotFoundException;
    
    /**
     * Reprint bill for an existing sale.
     * 
     * @param saleId Sale ID
     * @return Bill content as string
     * @throws SaleNotFoundException if sale not found
     */
    String reprintBill(int saleId) throws SaleNotFoundException;
    
    /**
     * Get sales by product ID.
     * 
     * @param productId Product ID
     * @return List of sales containing the product
     */
    List<Sale> getSalesByProduct(int productId);
    
    /**
     * Get sales trend (daily sales for last N days).
     * 
     * @param days Number of days to include
     * @return Map of date to total sales amount
     */
    Map<Date, BigDecimal> getSalesTrend(int days);
}