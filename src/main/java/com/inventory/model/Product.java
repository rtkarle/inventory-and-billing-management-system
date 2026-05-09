package com.inventory.model;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

/**
 * Product model representing inventory items with pricing and stock information.
 */
public class Product {
    private int id;
    private String name;
    private int categoryId;
    private BigDecimal price;
    private int quantity;
    private int supplierId;
    private Date createdAt;
    private Date updatedAt;
    
    // Constructors
    public Product() {
        this.createdAt = new Date();
        this.updatedAt = new Date();
        this.price = BigDecimal.ZERO;
        this.quantity = 0;
    }
    
    public Product(String name, int categoryId, BigDecimal price, int quantity, int supplierId) {
        this.name = name;
        this.categoryId = categoryId;
        this.price = price;
        this.quantity = quantity;
        this.supplierId = supplierId;
        this.createdAt = new Date();
        this.updatedAt = new Date();
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
        this.updatedAt = new Date();
    }
    
    public int getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
        this.updatedAt = new Date();
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
        this.updatedAt = new Date();
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.updatedAt = new Date();
    }
    
    public int getSupplierId() {
        return supplierId;
    }
    
    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
        this.updatedAt = new Date();
    }
    
    public Date getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }
    
    public Date getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    // Validation methods
    public boolean isValid() {
        return validateName() && validatePrice() && validateQuantity() && 
               validateCategoryId() && validateSupplierId();
    }
    
    public boolean validateName() {
        return name != null && !name.trim().isEmpty() && name.length() <= 100;
    }
    
    public boolean validatePrice() {
        return price != null && price.compareTo(BigDecimal.ZERO) >= 0;
    }
    
    public boolean validateQuantity() {
        return quantity >= 0;
    }
    
    public boolean validateCategoryId() {
        return categoryId > 0;
    }
    
    public boolean validateSupplierId() {
        return supplierId > 0;
    }
    
    // Business methods
    public boolean isLowStock(int threshold) {
        return quantity <= threshold;
    }
    
    public boolean isOutOfStock() {
        return quantity == 0;
    }
    
    public boolean hasSufficientStock(int requestedQuantity) {
        return quantity >= requestedQuantity;
    }
    
    public BigDecimal getTotalValue() {
        return price.multiply(new BigDecimal(quantity));
    }
    
    public void increaseStock(int amount) {
        if (amount > 0) {
            this.quantity += amount;
            this.updatedAt = new Date();
        }
    }
    
    public void decreaseStock(int amount) {
        if (amount > 0 && amount <= quantity) {
            this.quantity -= amount;
            this.updatedAt = new Date();
        }
    }
    
    // toString, equals, hashCode
    @Override
    public String toString() {
        return "Product{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", categoryId=" + categoryId +
                ", price=" + price +
                ", quantity=" + quantity +
                ", supplierId=" + supplierId +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return id == product.id && 
               categoryId == product.categoryId && 
               quantity == product.quantity && 
               supplierId == product.supplierId && 
               Objects.equals(name, product.name) && 
               Objects.equals(price, product.price);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, name, categoryId, price, quantity, supplierId);
    }
}