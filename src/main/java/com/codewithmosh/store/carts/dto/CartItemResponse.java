package com.codewithmosh.store.carts.dto;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class CartItemResponse {
    private CartProductResponse product;
    private int quantity;
    private BigDecimal totalPrice;
}

/*
Nested mapping: If your CartItemResponse has a property CartProductDto product
and CartItem has a Product product, MapStruct will try to map the nested product object recursively.
Since the fields inside Product and CartProductDto match, MapStruct does this automatically.
=> It will map also objects if same name (product) and have common fields.
*/