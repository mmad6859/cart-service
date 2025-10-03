package com.miniproject.cartservice.exception;

public class CartAlreadyExistsException extends RuntimeException  {
    public CartAlreadyExistsException(String s) {
        super(s);
    }
}
