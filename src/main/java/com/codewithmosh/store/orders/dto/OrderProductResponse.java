package com.codewithmosh.store.orders.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class OrderProductResponse {
    private Long id;
    private String name;
    private BigDecimal price;
}
