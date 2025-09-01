package com.example.checkouthailo.exception;

public class EmptyCartException extends RuntimeException {
    
    public EmptyCartException(String message) {
        super(message);
    }
}
