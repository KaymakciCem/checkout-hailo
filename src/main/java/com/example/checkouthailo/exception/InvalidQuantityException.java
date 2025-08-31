package com.example.checkouthailo.exception;

public class InvalidQuantityException extends RuntimeException {
    
    public InvalidQuantityException(String message) {
        super(message);
    }
    
    public InvalidQuantityException(Integer quantity) {
        super("Invalid quantity: " + quantity + ". Quantity must be positive.");
    }
}
