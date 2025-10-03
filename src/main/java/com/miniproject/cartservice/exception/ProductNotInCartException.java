package com.miniproject.cartservice.exception;

public class ProductNotInCartException extends RuntimeException {
    public ProductNotInCartException(String s) {
        super(s);
    }
}
