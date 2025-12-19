package com.codewithmosh.store.carts.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CartProductResponse {
    private Long id;
    private String name;
    private BigDecimal price;
}
