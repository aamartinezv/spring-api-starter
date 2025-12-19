package com.codewithmosh.store.common.exceptions;

public class OrderNotFoundException extends ResourceNotFoundException {
    public OrderNotFoundException() {
        super("Order not found");
    }
    public OrderNotFoundException(String message) {
        super(message);
    }
}
