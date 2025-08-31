package com.example.checkouthailo.exception;

public class ItemNotFoundException extends RuntimeException {
    
    public ItemNotFoundException(String message) {
        super(message);
    }
    
    public ItemNotFoundException(Long itemId) {
        super("Item not found with id: " + itemId);
    }
    
    public ItemNotFoundException(String fieldName, String value) {
        super("Item not found with " + fieldName + ": " + value);
    }
}
