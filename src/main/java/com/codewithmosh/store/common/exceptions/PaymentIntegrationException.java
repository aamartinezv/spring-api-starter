package com.codewithmosh.store.common.exceptions;

public class PaymentIntegrationException extends RuntimeException {
    public PaymentIntegrationException() {
        super("Payment processing failed. Please try again.");
    }
    public PaymentIntegrationException(String message) {
        super(message);
    }
}
