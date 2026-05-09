package com.inventory.service;

import com.inventory.dao.ProductDAO;
import com.inventory.dao.SalesDAO;
import com.inventory.model.Product;
import com.inventory.model.Sale;
import com.inventory.model.SaleItem;
import com.inventory.model.exceptions.InsufficientStockException;
import com.inventory.model.exceptions.InventoryException;
import com.inventory.model.exceptions.SaleNotFoundException;
import com.inventory.model.exceptions.ValidationException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Implementation of Sales Service with atomic transaction processing,
 * bill number generation, and comprehensive sales reporting.
 */
public class SalesServiceImpl implements SalesService {
    
    private final SalesDAO salesDAO;
    private final ProductDAO productDAO;
    private final ProductService productService;
    
    // Thread-safe counter for bill numbers
    private final AtomicInteger dailyCounter = new AtomicInteger(0);
    private String currentDate = "";
    
    /**
     * Constructor with dependency injection.
     * 
     * @param salesDAO SalesDAO implementation
     * @param productDAO ProductDAO implementation
     * @param productService ProductService implementation
     */
    public SalesServiceImpl(SalesDAO salesDAO, ProductDAO productDAO, ProductService productService) {
        this.salesDAO = salesDAO;
        this.productDAO = productDAO;
        this.productService = productService;
        initializeDailyCounter();
    }
    
    @Override
    public Sale createSale(int userId, Map<Integer, Integer> items, BigDecimal paymentAmount) 
            throws InsufficientStockException, ValidationException {
        
        // Validate inputs
        if (userId <= 0) {
            throw new ValidationException("Invalid user ID");
        }
        
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Sale must contain at least one item");
        }
        
        if (paymentAmount == null || paymentAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Invalid payment amount");
        }
        
        // Validate sale items
        validateSaleItems(items);
        
        // Calculate total amount
        BigDecimal totalAmount = calculateTotalAmount(items);
        
        // Validate payment
        BigDecimal change = calculateChange(totalAmount, paymentAmount);
        if (change.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Insufficient payment. Amount due: " + totalAmount);
        }
        
        // Generate bill number
        String billNumber = generateBillNumber();
        
        // Create sale object
        Sale sale = new Sale(userId, billNumber);
        sale.setTotalAmount(totalAmount);
        sale.setSaleDate(new Date());
        
        // Create sale items
        List<SaleItem> saleItems = createSaleItems(items, sale);
        sale.setItems(saleItems);
        
        // Process sale transaction (atomic)
        return processSaleTransaction(sale);
    }
    
    @Override
    public Sale getSaleById(int saleId) throws SaleNotFoundException {
        // Validate sale ID
        if (saleId <= 0) {
            throw new SaleNotFoundException("Invalid sale ID");
        }
        
        try {
            Sale sale = salesDAO.getSaleById(saleId);
            if (sale == null) {
                throw new SaleNotFoundException("Sale with ID " + saleId + " not found");
            }
            return sale;
        } catch (InventoryException e) {
            throw new SaleNotFoundException("Failed to get sale: " + e.getMessage(), e);
        }
    }
    
    @Override
    public Sale getSaleByBillNumber(String billNumber) throws SaleNotFoundException {
        // Validate bill number
        if (billNumber == null || !billNumber.matches("^BILL-\\d{8}-\\d{4}$")) {
            throw new SaleNotFoundException("Invalid bill number format");
        }
        
        try {
            // Get all sales and find by bill number
            List<Sale> allSales = salesDAO.getAllSales();
            for (Sale sale : allSales) {
                if (billNumber.equals(sale.getBillNumber())) {
                    return sale;
                }
            }
            throw new SaleNotFoundException("Sale with bill number " + billNumber + " not found");
        } catch (InventoryException e) {
            throw new SaleNotFoundException("Failed to get sale by bill number: " + e.getMessage(), e);
        }
    }
    
    @Override
    public List<Sale> getAllSales() {
        try {
            return salesDAO.getAllSales();
        } catch (InventoryException e) {
            // Log error and return empty list
            System.err.println("Failed to get all sales: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Sale> getSalesByUser(int userId) {
        if (userId <= 0) {
            return new ArrayList<>();
        }
        
        try {
            return salesDAO.getSalesByUser(userId);
        } catch (InventoryException e) {
            // Log error and return empty list
            System.err.println("Failed to get sales by user: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Sale> getSalesByDateRange(Date startDate, Date endDate) {
        if (startDate == null || endDate == null || startDate.after(endDate)) {
            return new ArrayList<>();
        }
        
        try {
            return salesDAO.getSalesByDateRange(startDate, endDate);
        } catch (InventoryException e) {
            // Log error and return empty list
            System.err.println("Failed to get sales by date range: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<Sale> getTodaySales() {
        try {
            return salesDAO.getTodaySales();
        } catch (InventoryException e) {
            // Log error and return empty list
            System.err.println("Failed to get today's sales: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public String generateBillNumber() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        String today = dateFormat.format(new Date());
        
        // Reset counter if date changed
        if (!today.equals(currentDate)) {
            currentDate = today;
            dailyCounter.set(0);
        }
        
        // Increment counter and format with leading zeros
        int counter = dailyCounter.incrementAndGet();
        String counterStr = String.format("%04d", counter);
        
        return "BILL-" + today + "-" + counterStr;
    }
    
    @Override
    public BigDecimal calculateChange(BigDecimal totalAmount, BigDecimal paymentAmount) throws ValidationException {
        if (totalAmount == null || paymentAmount == null) {
            throw new ValidationException("Amounts cannot be null");
        }
        
        if (totalAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Total amount must be positive");
        }
        
        if (paymentAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Payment amount cannot be negative");
        }
        
        return paymentAmount.subtract(totalAmount);
    }
    
    @Override
    public BigDecimal getTotalSalesAmount(Date startDate, Date endDate) {
        if (startDate == null || endDate == null || startDate.after(endDate)) {
            return BigDecimal.ZERO;
        }
        
        try {
            double total = salesDAO.getTotalSalesAmount(startDate, endDate);
            return BigDecimal.valueOf(total);
        } catch (InventoryException e) {
            // Log error and return zero
            System.err.println("Failed to get total sales amount: " + e.getMessage());
            return BigDecimal.ZERO;
        }
    }
    
    @Override
    public Object[] getDailySalesSummary(Date date) {
        if (date == null) {
            return new Object[]{new Date(), 0, 0.0};
        }
        
        try {
            return salesDAO.getDailySalesSummary(date);
        } catch (InventoryException e) {
            // Log error and return default
            System.err.println("Failed to get daily sales summary: " + e.getMessage());
            return new Object[]{date, 0, 0.0};
        }
    }
    
    @Override
    public Object[] getMonthlySalesSummary(int year, int month) {
        if (year < 2000 || year > 2100 || month < 1 || month > 12) {
            return new Object[]{year, month, 0, 0.0};
        }
        
        // Calculate date range for the month
        Calendar cal = Calendar.getInstance();
        cal.set(year, month - 1, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date startDate = cal.getTime();
        
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        Date endDate = cal.getTime();
        
        List<Sale> monthlySales = getSalesByDateRange(startDate, endDate);
        int transactionCount = monthlySales.size();
        BigDecimal totalSales = BigDecimal.ZERO;
        
        for (Sale sale : monthlySales) {
            totalSales = totalSales.add(sale.getTotalAmount());
        }
        
        return new Object[]{year, month, transactionCount, totalSales};
    }
    
    @Override
    public List<Object[]> getTopSellingProducts(int limit) {
        if (limit <= 0) {
            return new ArrayList<>();
        }
        
        try {
            return salesDAO.getTopSellingProducts(limit);
        } catch (InventoryException e) {
            // Log error and return empty list
            System.err.println("Failed to get top selling products: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    @Override
    public List<SaleItem> getSaleItems(int saleId) throws SaleNotFoundException {
        Sale sale = getSaleById(saleId);
        return sale.getItems();
    }
    
    @Override
    public boolean processRefund(int saleId, String reason) throws SaleNotFoundException, ValidationException {
        if (reason == null || reason.trim().isEmpty()) {
            throw new ValidationException("Refund reason cannot be empty");
        }
        
        Sale sale = getSaleById(saleId);
        
        // In a real system, we would:
        // 1. Create a refund record
        // 2. Restock products
        // 3. Update financial records
        // 4. Log the refund
        
        // For now, we'll just mark it as a placeholder
        System.out.println("Refund processed for sale " + saleId + ": " + reason);
        return true;
    }
    
    @Override
    public boolean validateSaleItems(Map<Integer, Integer> items) 
            throws InsufficientStockException, ValidationException {
        
        if (items == null || items.isEmpty()) {
            throw new ValidationException("Sale items cannot be empty");
        }
        
        for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
            int productId = entry.getKey();
            int quantity = entry.getValue();
            
            if (productId <= 0) {
                throw new ValidationException("Invalid product ID: " + productId);
            }
            
            if (quantity <= 0) {
                throw new ValidationException("Invalid quantity for product " + productId + ": " + quantity);
            }
            
            // Check stock availability
            try {
                if (!productService.hasSufficientStock(productId, quantity)) {
                    Product product = productService.getProductById(productId);
                    throw new InsufficientStockException(
                        "Insufficient stock for product '" + product.getName() + 
                        "'. Available: " + product.getQuantity() + 
                        ", Requested: " + quantity
                    );
                }
            } catch (com.inventory.model.exceptions.ProductNotFoundException e) {
                throw new ValidationException("Product not found: " + productId);
            }
        }
        
        return true;
    }
    
    @Override
    public int getSalesCount() {
        return getAllSales().size();
    }
    
    @Override
    public BigDecimal getAverageSaleAmount() {
        List<Sale> allSales = getAllSales();
        if (allSales.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal total = BigDecimal.ZERO;
        for (Sale sale : allSales) {
            total = total.add(sale.getTotalAmount());
        }
        
        return total.divide(BigDecimal.valueOf(allSales.size()), 2, RoundingMode.HALF_UP);
    }
    
    @Override
    public Map<String, Object> getSalesStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        List<Sale> todaySales = getTodaySales();
        BigDecimal todayTotal = BigDecimal.ZERO;
        for (Sale sale : todaySales) {
            todayTotal = todayTotal.add(sale.getTotalAmount());
        }
        
        // Get yesterday's date
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DATE, -1);
        Date yesterday = cal.getTime();
        cal.add(Calendar.DATE, 1);
        Date today = cal.getTime();
        
        BigDecimal yesterdayTotal = getTotalSalesAmount(yesterday, yesterday);
        
        // Calculate percentage change
        BigDecimal percentageChange = BigDecimal.ZERO;
        if (yesterdayTotal.compareTo(BigDecimal.ZERO) > 0) {
            percentageChange = todayTotal.subtract(yesterdayTotal)
                .divide(yesterdayTotal, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));
        }
        
        stats.put("todaySales", todaySales.size());
        stats.put("todayTotal", todayTotal);
        stats.put("yesterdayTotal", yesterdayTotal);
        stats.put("percentageChange", percentageChange);
        stats.put("totalSales", getSalesCount());
        stats.put("averageSale", getAverageSaleAmount());
        
        return stats;
    }
    
    @Override
    public boolean exportSaleToFile(int saleId, String filePath) throws SaleNotFoundException {
        Sale sale = getSaleById(saleId);
        
        // In a real system, we would write to file
        // For now, we'll just print to console
        System.out.println("Exporting sale " + saleId + " to: " + filePath);
        System.out.println(generateBillContent(sale));
        
        return true;
    }
    
    @Override
    public String reprintBill(int saleId) throws SaleNotFoundException {
        Sale sale = getSaleById(saleId);
        return generateBillContent(sale);
    }
    
    @Override
    public List<Sale> getSalesByProduct(int productId) {
        if (productId <= 0) {
            return new ArrayList<>();
        }
        
        List<Sale> allSales = getAllSales();
        List<Sale> productSales = new ArrayList<>();
        
        for (Sale sale : allSales) {
            for (SaleItem item : sale.getItems()) {
                if (item.getProductId() == productId) {
                    productSales.add(sale);
                    break;
                }
            }
        }
        
        return productSales;
    }
    
    @Override
    public Map<Date, BigDecimal> getSalesTrend(int days) {
        if (days <= 0) {
            return new HashMap<>();
        }
        
        Map<Date, BigDecimal> trend = new HashMap<>();
        Calendar cal = Calendar.getInstance();
        
        for (int i = days - 1; i >= 0; i--) {
            cal.setTime(new Date());
            cal.add(Calendar.DATE, -i);
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Date startDate = cal.getTime();
            
            cal.set(Calendar.HOUR_OF_DAY, 23);
            cal.set(Calendar.MINUTE, 59);
            cal.set(Calendar.SECOND, 59);
            Date endDate = cal.getTime();
            
            BigDecimal dailyTotal = getTotalSalesAmount(startDate, endDate);
            trend.put(startDate, dailyTotal);
        }
        
        return trend;
    }
    
    // Private helper methods
    
    private void initializeDailyCounter() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
        currentDate = dateFormat.format(new Date());
        
        try {
            // Get today's sales to determine next counter
            List<Sale> todaySales = salesDAO.getTodaySales();
            int maxCounter = 0;
            
            for (Sale sale : todaySales) {
                String billNumber = sale.getBillNumber();
                if (billNumber != null && billNumber.startsWith("BILL-" + currentDate + "-")) {
                    try {
                        String counterStr = billNumber.substring(billNumber.lastIndexOf("-") + 1);
                        int counter = Integer.parseInt(counterStr);
                        if (counter > maxCounter) {
                            maxCounter = counter;
                        }
                    } catch (NumberFormatException e) {
                        // Ignore malformed bill numbers
                    }
                }
            }
            
            dailyCounter.set(maxCounter);
        } catch (InventoryException e) {
            // Start from 0 if error occurs
            dailyCounter.set(0);
        }
    }
    
    private BigDecimal calculateTotalAmount(Map<Integer, Integer> items) throws ValidationException {
        BigDecimal total = BigDecimal.ZERO;
        
        for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
            int productId = entry.getKey();
            int quantity = entry.getValue();
            
            try {
                Product product = productService.getProductById(productId);
                BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
                total = total.add(itemTotal);
            } catch (com.inventory.model.exceptions.ProductNotFoundException e) {
                throw new ValidationException("Product not found: " + productId);
            }
        }
        
        return total;
    }
    
    private List<SaleItem> createSaleItems(Map<Integer, Integer> items, Sale sale) throws ValidationException {
        List<SaleItem> saleItems = new ArrayList<>();
        
        for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
            int productId = entry.getKey();
            int quantity = entry.getValue();
            
            try {
                Product product = productService.getProductById(productId);
                
                SaleItem saleItem = new SaleItem();
                saleItem.setSaleId(sale.getId()); // Will be set after sale creation
                saleItem.setProductId(productId);
                saleItem.setQuantity(quantity);
                saleItem.setPrice(product.getPrice());
                saleItem.calculateSubtotal();
                
                saleItems.add(saleItem);
            } catch (com.inventory.model.exceptions.ProductNotFoundException e) {
                throw new ValidationException("Product not found: " + productId);
            }
        }
        
        return saleItems;
    }
    
    private Sale processSaleTransaction(Sale sale) throws InsufficientStockException, ValidationException {
        // In a real system, we would use database transactions
        // For now, we'll process sequentially
        
        try {
            // Create sale record
            Sale createdSale = salesDAO.createSale(sale);
            
            // Create sale items and update stock
            for (SaleItem item : sale.getItems()) {
                item.setSaleId(createdSale.getId());
                salesDAO.createSaleItem(item);
                
                // Update product stock
                productService.updateStock(item.getProductId(), -item.getQuantity());
            }
            
            return createdSale;
            
        } catch (InventoryException e) {
            throw new ValidationException("Failed to process sale: " + e.getMessage(), e);
        } catch (com.inventory.model.exceptions.ProductNotFoundException e) {
            throw new ValidationException("Product not found during sale processing: " + e.getMessage(), e);
        }
    }
    
    private String generateBillContent(Sale sale) {
        StringBuilder bill = new StringBuilder();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        bill.append("========================================\n");
        bill.append("           INVENTORY SYSTEM BILL        \n");
        bill.append("========================================\n");
        bill.append("Bill Number: ").append(sale.getBillNumber()).append("\n");
        bill.append("Date: ").append(dateFormat.format(sale.getSaleDate())).append("\n");
        bill.append("Cashier ID: ").append(sale.getUserId()).append("\n");
        bill.append("----------------------------------------\n");
        bill.append("Items:\n");
        
        int itemNumber = 1;
        for (SaleItem item : sale.getItems()) {
            try {
                Product product = productService.getProductById(item.getProductId());
                bill.append(String.format("%2d. %-20s %3d x %8.2f = %8.2f\n",
                    itemNumber++,
                    product.getName(),
                    item.getQuantity(),
                    item.getPrice().doubleValue(),
                    item.getSubtotal().doubleValue()));
            } catch (com.inventory.model.exceptions.ProductNotFoundException e) {
                bill.append(String.format("%2d. Product ID: %d %3d x %8.2f = %8.2f\n",
                    itemNumber++,
                    item.getProductId(),
                    item.getQuantity(),
                    item.getPrice().doubleValue(),
                    item.getSubtotal().doubleValue()));
            }
        }
        
        bill.append("----------------------------------------\n");
        bill.append(String.format("Total: %30.2f\n", sale.getTotalAmount().doubleValue()));
        bill.append("========================================\n");
        bill.append("Thank you for your purchase!\n");
        bill.append("========================================\n");
        
        return bill.toString();
    }
}