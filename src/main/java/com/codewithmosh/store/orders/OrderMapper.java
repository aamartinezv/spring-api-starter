package com.codewithmosh.store.orders;

import com.codewithmosh.store.orders.dto.OrderResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderResponse toDto(Order order);
}
