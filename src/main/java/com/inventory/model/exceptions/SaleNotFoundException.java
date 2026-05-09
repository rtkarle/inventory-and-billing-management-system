package com.inventory.model.exceptions;

/**
 * Exception thrown when a sale is not found.
 */
public class SaleNotFoundException extends InventoryException {
    
    public SaleNotFoundException() {
        super("Sale not found");
    }
    
    public SaleNotFoundException(int saleId) {
        super("Sale with ID " + saleId + " not found");
    }
    
    public SaleNotFoundException(String message) {
        super(message);
    }
    
    public SaleNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public SaleNotFoundException(Throwable cause) {
        super(cause);
    }
}