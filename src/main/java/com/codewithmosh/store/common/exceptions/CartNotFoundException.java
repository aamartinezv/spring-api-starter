package com.codewithmosh.store.common.exceptions;

public class CartNotFoundException extends ResourceNotFoundException {
    public CartNotFoundException() {
        super("Cart not found");
    }
    public CartNotFoundException(String message) {
        super(message);
    }
}
