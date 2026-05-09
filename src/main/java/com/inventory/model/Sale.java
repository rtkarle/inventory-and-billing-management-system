package com.inventory.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Sale model representing a sales transaction.
 */
public class Sale {
    private int id;
    private int userId;
    private BigDecimal totalAmount;
    private Date saleDate;
    private String billNumber;
    private List<SaleItem> items;
    
    // Constructors
    public Sale() {
        this.items = new ArrayList<>();
        this.saleDate = new Date();
        this.totalAmount = BigDecimal.ZERO;
    }
    
    public Sale(int userId, String billNumber) {
        this.userId = userId;
        this.billNumber = billNumber;
        this.items = new ArrayList<>();
        this.saleDate = new Date();
        this.totalAmount = BigDecimal.ZERO;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public Date getSaleDate() {
        return saleDate;
    }
    
    public void setSaleDate(Date saleDate) {
        this.saleDate = saleDate;
    }
    
    public String getBillNumber() {
        return billNumber;
    }
    
    public void setBillNumber(String billNumber) {
        this.billNumber = billNumber;
    }
    
    public List<SaleItem> getItems() {
        return items;
    }
    
    public void setItems(List<SaleItem> items) {
        this.items = items;
        calculateTotal();
    }
    
    // Business methods
    public void addItem(SaleItem item) {
        if (item != null) {
            items.add(item);
            calculateTotal();
        }
    }
    
    public void removeItem(SaleItem item) {
        if (item != null) {
            items.remove(item);
            calculateTotal();
        }
    }
    
    public void calculateTotal() {
        totalAmount = BigDecimal.ZERO;
        for (SaleItem item : items) {
            totalAmount = totalAmount.add(item.getSubtotal());
        }
    }
    
    public int getTotalItems() {
        return items.size();
    }
    
    public int getTotalQuantity() {
        int total = 0;
        for (SaleItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }
    
    // Validation methods
    public boolean isValid() {
        return validateUserId() && validateBillNumber() && validateItems() && validateTotal();
    }
    
    public boolean validateUserId() {
        return userId > 0;
    }
    
    public boolean validateBillNumber() {
        return billNumber != null && billNumber.matches("^BILL-\\d{8}-\\d{4}$");
    }
    
    public boolean validateItems() {
        return items != null && !items.isEmpty();
    }
    
    public boolean validateTotal() {
        BigDecimal calculatedTotal = BigDecimal.ZERO;
        for (SaleItem item : items) {
            calculatedTotal = calculatedTotal.add(item.getSubtotal());
        }
        return totalAmount.compareTo(calculatedTotal) == 0;
    }
    
    // toString, equals, hashCode
    @Override
    public String toString() {
        return "Sale{" +
                "id=" + id +
                ", userId=" + userId +
                ", totalAmount=" + totalAmount +
                ", saleDate=" + saleDate +
                ", billNumber='" + billNumber + '\'' +
                ", items=" + items.size() +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Sale sale = (Sale) o;
        return id == sale.id && 
               userId == sale.userId && 
               Objects.equals(billNumber, sale.billNumber);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, userId, billNumber);
    }
}