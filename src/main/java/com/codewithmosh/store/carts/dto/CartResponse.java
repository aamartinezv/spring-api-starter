package com.codewithmosh.store.carts.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class CartResponse {
    private UUID id;
    private List<CartItemResponse> items = new ArrayList<>();     // Initialize with an empty list so that when the cart has no items, JSON will show "items": [] instead of "items": null
    private BigDecimal totalPrice = BigDecimal.ZERO;
}
