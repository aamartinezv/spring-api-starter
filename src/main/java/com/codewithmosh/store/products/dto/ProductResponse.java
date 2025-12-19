package com.codewithmosh.store.products.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@AllArgsConstructor
@Getter
public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Byte categoryId;
}

/*
public class ProductResponse {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Category category; // In this case we must use @JsonBackReference in Category entity for 'products' to prevent infinite recursion during serialization (Obj -> JSON)
}

 */