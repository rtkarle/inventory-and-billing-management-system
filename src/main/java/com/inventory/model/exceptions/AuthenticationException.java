package com.inventory.model.exceptions;

/**
 * Exception thrown when authentication fails.
 */
public class AuthenticationException extends InventoryException {
    
    public AuthenticationException() {
        super("Authentication failed");
    }
    
    public AuthenticationException(String message) {
        super(message);
    }
    
    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    public AuthenticationException(Throwable cause) {
        super(cause);
    }
}