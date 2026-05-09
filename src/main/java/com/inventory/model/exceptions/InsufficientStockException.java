package com.inventory.model.exceptions;

/**
 * Exception thrown when there is insufficient stock for a product.
 */
public class InsufficientStockException extends InventoryException {
    
    public InsufficientStockException() {
        super("Insufficient stock");
    }
    
    public InsufficientStockException(int productId, int requested, int available) {
        super("Insufficient stock for product ID " + productId + 
              ": requested " + requested + ", available " + available);
    }
    
    public InsufficientStockException(String message) {
        super(message);
    }
    
    public InsufficientStockException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public InsufficientStockException(Throwable cause) {
        super(cause);
    }
}