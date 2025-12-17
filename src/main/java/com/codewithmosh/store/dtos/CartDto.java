package com.codewithmosh.store.dtos;

import com.codewithmosh.store.entities.CartItem;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class CartDto {
    private UUID id;
    private List<CartItemDto> items = new ArrayList<>();     // Initialize with an empty list so that when the cart has no items, JSON will show "items": [] instead of "items": null
    private BigDecimal totalPrice = BigDecimal.ZERO;
}
