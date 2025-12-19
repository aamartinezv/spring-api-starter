package com.codewithmosh.store.products;

import com.codewithmosh.store.products.dto.ProductRequest;
import com.codewithmosh.store.products.dto.ProductResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ProductMapper {
    @Mapping(target = "categoryId", source = "category.id")
    ProductResponse toDto(Product product);
    Product toEntity(ProductRequest request);
    void update(ProductRequest request, @MappingTarget Product product);
}
