package com.miniproject.cartservice.exception;

public class CartOwnershipException extends RuntimeException {
    public CartOwnershipException(String message) {
        super(message);
    }
    public CartOwnershipException(String message, Throwable cause) {
        super(message, cause);
    }
}
