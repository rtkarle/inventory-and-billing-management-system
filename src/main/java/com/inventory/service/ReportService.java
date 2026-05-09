package com.inventory.service;

import com.inventory.model.Product;
import com.inventory.model.Sale;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Reporting Service interface for generating various reports including
 * daily, monthly, inventory reports with export functionality.
 */
public interface ReportService {
    
    /**
     * Generate daily sales report.
     * 
     * @param date Date for report
     * @return DailySalesReport object containing report data
     */
    DailySalesReport generateDailySalesReport(Date date);
    
    /**
     * Generate monthly sales report.
     * 
     * @param year Year
     * @param month Month (1-12)
     * @return MonthlySalesReport object containing report data
     */
    MonthlySalesReport generateMonthlySalesReport(int year, int month);
    
    /**
     * Generate inventory status report.
     * 
     * @return InventoryReport object containing inventory data
     */
    InventoryReport generateInventoryReport();
    
    /**
     * Generate low stock report.
     * 
     * @param threshold Low stock threshold
     * @return LowStockReport object containing low stock items
     */
    LowStockReport generateLowStockReport(int threshold);
    
    /**
     * Generate product performance report.
     * 
     * @param startDate Start date
     * @param endDate End date
     * @param limit Number of top products to include
     * @return ProductPerformanceReport object containing performance data
     */
    ProductPerformanceReport generateProductPerformanceReport(Date startDate, Date endDate, int limit);
    
    /**
     * Generate sales trend report.
     * 
     * @param days Number of days to include
     * @return SalesTrendReport object containing trend data
     */
    SalesTrendReport generateSalesTrendReport(int days);
    
    /**
     * Export report to CSV file.
     * 
     * @param report Report object to export
     * @param filePath File path to export to
     * @return true if export successful
     */
    boolean exportReportToCSV(Object report, String filePath);
    
    /**
     * Export report to text file.
     * 
     * @param report Report object to export
     * @param filePath File path to export to
     * @return true if export successful
     */
    boolean exportReportToText(Object report, String filePath);
    
    /**
     * Generate financial summary report.
     * 
     * @param startDate Start date
     * @param endDate End date
     * @return FinancialSummaryReport object containing financial data
     */
    FinancialSummaryReport generateFinancialSummaryReport(Date startDate, Date endDate);
    
    /**
     * Generate customer sales report (by user).
     * 
     * @param startDate Start date
     * @param endDate End date
     * @return CustomerSalesReport object containing customer sales data
     */
    CustomerSalesReport generateCustomerSalesReport(Date startDate, Date endDate);
    
    /**
     * Generate category-wise sales report.
     * 
     * @param startDate Start date
     * @param endDate End date
     * @return CategorySalesReport object containing category sales data
     */
    CategorySalesReport generateCategorySalesReport(Date startDate, Date endDate);
    
    /**
     * Generate stock movement report.
     * 
     * @param startDate Start date
     * @param endDate End date
     * @return StockMovementReport object containing stock movement data
     */
    StockMovementReport generateStockMovementReport(Date startDate, Date endDate);
    
    /**
     * Generate comprehensive business report.
     * 
     * @param startDate Start date
     * @param endDate End date
     * @return BusinessReport object containing comprehensive business data
     */
    BusinessReport generateBusinessReport(Date startDate, Date endDate);
    
    /**
     * Get report formats available for export.
     * 
     * @return List of available export formats
     */
    List<String> getAvailableExportFormats();
    
    /**
     * Get report templates.
     * 
     * @return Map of report type to template name
     */
    Map<String, String> getReportTemplates();
    
    /**
     * Schedule report generation.
     * 
     * @param reportType Type of report to schedule
     * @param schedule Schedule configuration
     * @return Schedule ID
     */
    String scheduleReport(String reportType, Map<String, Object> schedule);
    
    /**
     * Cancel scheduled report.
     * 
     * @param scheduleId Schedule ID
     * @return true if cancellation successful
     */
    boolean cancelScheduledReport(String scheduleId);
    
    // Report Data Classes
    
    class DailySalesReport {
        private Date date;
        private int transactionCount;
        private BigDecimal totalSales;
        private BigDecimal averageSale;
        private List<Sale> sales;
        private List<Object[]> topProducts;
        
        // Getters and setters
        public Date getDate() { return date; }
        public void setDate(Date date) { this.date = date; }
        
        public int getTransactionCount() { return transactionCount; }
        public void setTransactionCount(int transactionCount) { this.transactionCount = transactionCount; }
        
        public BigDecimal getTotalSales() { return totalSales; }
        public void setTotalSales(BigDecimal totalSales) { this.totalSales = totalSales; }
        
        public BigDecimal getAverageSale() { return averageSale; }
        public void setAverageSale(BigDecimal averageSale) { this.averageSale = averageSale; }
        
        public List<Sale> getSales() { return sales; }
        public void setSales(List<Sale> sales) { this.sales = sales; }
        
        public List<Object[]> getTopProducts() { return topProducts; }
        public void setTopProducts(List<Object[]> topProducts) { this.topProducts = topProducts; }
    }
    
    class MonthlySalesReport {
        private int year;
        private int month;
        private int transactionCount;
        private BigDecimal totalSales;
        private BigDecimal averageSale;
        private Map<Date, BigDecimal> dailyBreakdown;
        private List<Object[]> topProducts;
        private BigDecimal growthPercentage; // Compared to previous month
        
        // Getters and setters
        public int getYear() { return year; }
        public void setYear(int year) { this.year = year; }
        
        public int getMonth() { return month; }
        public void setMonth(int month) { this.month = month; }
        
        public int getTransactionCount() { return transactionCount; }
        public void setTransactionCount(int transactionCount) { this.transactionCount = transactionCount; }
        
        public BigDecimal getTotalSales() { return totalSales; }
        public void setTotalSales(BigDecimal totalSales) { this.totalSales = totalSales; }
        
        public BigDecimal getAverageSale() { return averageSale; }
        public void setAverageSale(BigDecimal averageSale) { this.averageSale = averageSale; }
        
        public Map<Date, BigDecimal> getDailyBreakdown() { return dailyBreakdown; }
        public void setDailyBreakdown(Map<Date, BigDecimal> dailyBreakdown) { this.dailyBreakdown = dailyBreakdown; }
        
        public List<Object[]> getTopProducts() { return topProducts; }
        public void setTopProducts(List<Object[]> topProducts) { this.topProducts = topProducts; }
        
        public BigDecimal getGrowthPercentage() { return growthPercentage; }
        public void setGrowthPercentage(BigDecimal growthPercentage) { this.growthPercentage = growthPercentage; }
    }
    
    class InventoryReport {
        private int totalProducts;
        private BigDecimal totalValue;
        private int outOfStockCount;
        private int lowStockCount;
        private List<Product> outOfStockProducts;
        private List<Product> lowStockProducts;
        private Map<Integer, BigDecimal> categoryValues; // Category ID to total value
        private BigDecimal averageProductValue;
        
        // Getters and setters
        public int getTotalProducts() { return totalProducts; }
        public void setTotalProducts(int totalProducts) { this.totalProducts = totalProducts; }
        
        public BigDecimal getTotalValue() { return totalValue; }
        public void setTotalValue(BigDecimal totalValue) { this.totalValue = totalValue; }
        
        public int getOutOfStockCount() { return outOfStockCount; }
        public void setOutOfStockCount(int outOfStockCount) { this.outOfStockCount = outOfStockCount; }
        
        public int getLowStockCount() { return lowStockCount; }
        public void setLowStockCount(int lowStockCount) { this.lowStockCount = lowStockCount; }
        
        public List<Product> getOutOfStockProducts() { return outOfStockProducts; }
        public void setOutOfStockProducts(List<Product> outOfStockProducts) { this.outOfStockProducts = outOfStockProducts; }
        
        public List<Product> getLowStockProducts() { return lowStockProducts; }
        public void setLowStockProducts(List<Product> lowStockProducts) { this.lowStockProducts = lowStockProducts; }
        
        public Map<Integer, BigDecimal> getCategoryValues() { return categoryValues; }
        public void setCategoryValues(Map<Integer, BigDecimal> categoryValues) { this.categoryValues = categoryValues; }
        
        public BigDecimal getAverageProductValue() { return averageProductValue; }
        public void setAverageProductValue(BigDecimal averageProductValue) { this.averageProductValue = averageProductValue; }
    }
    
    class LowStockReport {
        private int threshold;
        private int lowStockCount;
        private BigDecimal totalValueAtRisk;
        private List<Product> lowStockProducts;
        private Map<Integer, Integer> categoryBreakdown; // Category ID to count
        
        // Getters and setters
        public int getThreshold() { return threshold; }
        public void setThreshold(int threshold) { this.threshold = threshold; }
        
        public int getLowStockCount() { return lowStockCount; }
        public void setLowStockCount(int lowStockCount) { this.lowStockCount = lowStockCount; }
        
        public BigDecimal getTotalValueAtRisk() { return totalValueAtRisk; }
        public void setTotalValueAtRisk(BigDecimal totalValueAtRisk) { this.totalValueAtRisk = totalValueAtRisk; }
        
        public List<Product> getLowStockProducts() { return lowStockProducts; }
        public void setLowStockProducts(List<Product> lowStockProducts) { this.lowStockProducts = lowStockProducts; }
        
        public Map<Integer, Integer> getCategoryBreakdown() { return categoryBreakdown; }
        public void setCategoryBreakdown(Map<Integer, Integer> categoryBreakdown) { this.categoryBreakdown = categoryBreakdown; }
    }
    
    class ProductPerformanceReport {
        private Date startDate;
        private Date endDate;
        private List<Object[]> topSellingProducts; // [productId, productName, quantitySold, revenue]
        private List<Object[]> leastSellingProducts;
        private BigDecimal totalRevenue;
        private int totalUnitsSold;
        private Map<Integer, BigDecimal> categoryRevenue; // Category ID to revenue
        
        // Getters and setters
        public Date getStartDate() { return startDate; }
        public void setStartDate(Date startDate) { this.startDate = startDate; }
        
        public Date getEndDate() { return endDate; }
        public void setEndDate(Date endDate) { this.endDate = endDate; }
        
        public List<Object[]> getTopSellingProducts() { return topSellingProducts; }
        public void setTopSellingProducts(List<Object[]> topSellingProducts) { this.topSellingProducts = topSellingProducts; }
        
        public List<Object[]> getLeastSellingProducts() { return leastSellingProducts; }
        public void setLeastSellingProducts(List<Object[]> leastSellingProducts) { this.leastSellingProducts = leastSellingProducts; }
        
        public BigDecimal getTotalRevenue() { return totalRevenue; }
        public void setTotalRevenue(BigDecimal totalRevenue) { this.totalRevenue = totalRevenue; }
        
        public int getTotalUnitsSold() { return totalUnitsSold; }
        public void setTotalUnitsSold(int totalUnitsSold) { this.totalUnitsSold = totalUnitsSold; }
        
        public Map<Integer, BigDecimal> getCategoryRevenue() { return categoryRevenue; }
        public void setCategoryRevenue(Map<Integer, BigDecimal> categoryRevenue) { this.categoryRevenue = categoryRevenue; }
    }
    
    class SalesTrendReport {
        private int days;
        private Map<Date, BigDecimal> dailySales;
        private BigDecimal totalSales;
        private BigDecimal averageDailySales;
        private BigDecimal growthRate;
        private Date peakSalesDay;
        private BigDecimal peakSalesAmount;
        
        // Getters and setters
        public int getDays() { return days; }
        public void setDays(int days) { this.days = days; }
        
        public Map<Date, BigDecimal> getDailySales() { return dailySales; }
        public void setDailySales(Map<Date, BigDecimal> dailySales) { this.dailySales = dailySales; }
        
        public BigDecimal getTotalSales() { return totalSales; }
        public void setTotalSales(BigDecimal totalSales) { this.totalSales = totalSales; }
        
        public BigDecimal getAverageDailySales() { return averageDailySales; }
        public void setAverageDailySales(BigDecimal averageDailySales) { this.averageDailySales = averageDailySales; }
        
        public BigDecimal getGrowthRate() { return growthRate; }
        public void setGrowthRate(BigDecimal growthRate) { this.growthRate = growthRate; }
        
        public Date getPeakSalesDay() { return peakSalesDay; }
        public void setPeakSalesDay(Date peakSalesDay) { this.peakSalesDay = peakSalesDay; }
        
        public BigDecimal getPeakSalesAmount() { return peakSalesAmount; }
        public void setPeakSalesAmount(BigDecimal peakSalesAmount) { this.peakSalesAmount = peakSalesAmount; }
    }
    
    // Additional report classes would be defined here...
}