package com.codewithmosh.store.carts;

import com.codewithmosh.store.carts.dto.CartItemResponse;
import com.codewithmosh.store.carts.dto.CartResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CartMapper {

    @Mapping(target = "totalPrice", expression = "java(cart.getTotalPrice())")
    CartResponse toDto(Cart cart);

    @Mapping(target = "totalPrice", expression = "java(cartItem.getTotalPrice())") //expression not source because it is a method call
    CartItemResponse toDto(CartItem cartItem);
}
