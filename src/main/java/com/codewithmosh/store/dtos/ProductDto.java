package com.codewithmosh.store.dtos;

import com.codewithmosh.store.entities.Category;
import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;

@AllArgsConstructor
@Getter
public class ProductDto {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Byte categoryId;
}

/*
public class ProductDto {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private Category category; // In this case we must use @JsonBackReference in Category entity for 'products' to prevent infinite recursion during serialization (Obj -> JSON)
}

 */