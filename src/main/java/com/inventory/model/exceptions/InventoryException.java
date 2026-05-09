package com.inventory.model.exceptions;

/**
 * Base exception for all inventory system exceptions.
 */
public class InventoryException extends Exception {
    
    public InventoryException() {
        super();
    }
    
    public InventoryException(String message) {
        super(message);
    }
    
    public InventoryException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public InventoryException(Throwable cause) {
        super(cause);
    }
}