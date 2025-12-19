package com.codewithmosh.store.products.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import java.math.BigDecimal;

@AllArgsConstructor
@Getter
public class ProductRequest {
    private String name;
    private String description;
    private BigDecimal price;
    private Byte categoryId;
}
