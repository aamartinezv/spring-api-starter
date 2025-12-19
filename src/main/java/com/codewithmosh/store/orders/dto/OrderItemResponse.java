package com.codewithmosh.store.orders.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class OrderItemResponse {
    private OrderProductResponse product;
    private Integer quantity;
    private BigDecimal totalPrice;
}
