package com.inventory.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * SaleItem model representing individual items within a sale.
 */
public class SaleItem {
    private int id;
    private int saleId;
    private int productId;
    private int quantity;
    private BigDecimal price; // Price at time of sale
    private BigDecimal subtotal;
    
    // Constructors
    public SaleItem() {
        this.price = BigDecimal.ZERO;
        this.subtotal = BigDecimal.ZERO;
    }
    
    public SaleItem(int saleId, int productId, int quantity, BigDecimal price) {
        this.saleId = saleId;
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
        calculateSubtotal();
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getSaleId() {
        return saleId;
    }
    
    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }
    
    public int getProductId() {
        return productId;
    }
    
    public void setProductId(int productId) {
        this.productId = productId;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        calculateSubtotal();
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
        calculateSubtotal();
    }
    
    public BigDecimal getSubtotal() {
        return subtotal;
    }
    
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
    
    // Business methods
    public void calculateSubtotal() {
        if (price != null && quantity > 0) {
            subtotal = price.multiply(new BigDecimal(quantity));
        } else {
            subtotal = BigDecimal.ZERO;
        }
    }
    
    // Validation methods
    public boolean isValid() {
        return validateSaleId() && validateProductId() && validateQuantity() && 
               validatePrice() && validateSubtotal();
    }
    
    public boolean validateSaleId() {
        return saleId > 0;
    }
    
    public boolean validateProductId() {
        return productId > 0;
    }
    
    public boolean validateQuantity() {
        return quantity > 0;
    }
    
    public boolean validatePrice() {
        return price != null && price.compareTo(BigDecimal.ZERO) > 0;
    }
    
    public boolean validateSubtotal() {
        calculateSubtotal();
        return subtotal != null && subtotal.compareTo(BigDecimal.ZERO) > 0;
    }
    
    // toString, equals, hashCode
    @Override
    public String toString() {
        return "SaleItem{" +
                "id=" + id +
                ", saleId=" + saleId +
                ", productId=" + productId +
                ", quantity=" + quantity +
                ", price=" + price +
                ", subtotal=" + subtotal +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SaleItem saleItem = (SaleItem) o;
        return id == saleItem.id && 
               saleId == saleItem.saleId && 
               productId == saleItem.productId && 
               quantity == saleItem.quantity && 
               Objects.equals(price, saleItem.price);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, saleId, productId, quantity, price);
    }
}