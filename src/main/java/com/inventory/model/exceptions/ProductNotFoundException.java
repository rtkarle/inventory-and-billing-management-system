package com.inventory.model.exceptions;

/**
 * Exception thrown when a product is not found.
 */
public class ProductNotFoundException extends InventoryException {
    
    public ProductNotFoundException() {
        super("Product not found");
    }
    
    public ProductNotFoundException(int productId) {
        super("Product with ID " + productId + " not found");
    }
    
    public ProductNotFoundException(String message) {
        super(message);
    }
    
    public ProductNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public ProductNotFoundException(Throwable cause) {
        super(cause);
    }
}