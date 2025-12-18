package com.codewithmosh.store.services;

import com.codewithmosh.store.entities.PaymentStatus;
import lombok.AllArgsConstructor;

public record PaymentResult (Long orderId, PaymentStatus paymentStatus) {}
