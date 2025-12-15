package com.codewithmosh.store.services;

import com.codewithmosh.store.dtos.CartDto;
import com.codewithmosh.store.dtos.CartItemDto;
import com.codewithmosh.store.entities.Cart;
import com.codewithmosh.store.entities.CartItem;
import com.codewithmosh.store.entities.Product;
import com.codewithmosh.store.exceptions.CartNotFoundException;
import com.codewithmosh.store.exceptions.ProductNotFoundException;
import com.codewithmosh.store.mappers.CartMapper;
import com.codewithmosh.store.repositories.CartRepository;
import com.codewithmosh.store.repositories.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class CartService {
    private CartRepository cartRepository;
    private CartMapper cartMapper;
    private ProductRepository productRepository;

    public CartDto createCart() {
        Cart cart = new Cart();
        cartRepository.save(cart);
        return cartMapper.toDto(cart);
    }

    public CartItemDto addToCart(UUID cartId, Long productId) {
        Cart cart = cartRepository.findById(cartId).orElse(null);
        if (cart == null)
            throw new CartNotFoundException();

        Product product = productRepository.findById(productId).orElse(null);
        if (product == null)
            throw new ProductNotFoundException();

        //Read Notes at the bottom
        /*
            We want to return ONLY THE CURRENT ADDED product with its cumulative quantities and
            totalPrice not all the products in the cart, POST for THIS product.
            When would you return the whole cart? in a separate GET API endpoint
            Instead of URI which is also correct
        */
        CartItem cartItem = cart.addItem(product);
        cartRepository.save(cart);
        return cartMapper.toDto(cartItem);
    }

    public CartItemDto updateItem(UUID cartId, Long productId, Integer quantity) {
        Cart cart = cartRepository.findWithItemsById(cartId).orElse(null); //or the pre-defined findById() but custom findWithItemsById() used for optimization, see notes in CartRepository
        if (cart == null)
            throw new CartNotFoundException();

        CartItem cartItem = cart.getItem(productId);
        if (cartItem == null)
            throw new ProductNotFoundException();

        cartItem.setQuantity(quantity);
        cartRepository.save(cart); //save the parent will affect the child due to PERSIST in Cart
        return cartMapper.toDto(cartItem);
    }

    public CartDto getCart(UUID cartId) {
        //Cart cart = cartRepository.findById(cartId).orElse(null); (see comments inside CartRepository)
        Cart cart = cartRepository.findWithItemsById(cartId).orElse(null);
        if (cart == null)
            throw new CartNotFoundException();

        return cartMapper.toDto(cart);
    }

    public void removeItem(UUID cartId, Long productId) {
        Cart cart = cartRepository.findWithItemsById(cartId).orElse(null);
        if (cart == null)
            throw new CartNotFoundException();

        //If product not found, no need to throw error, return 204
        cart.removeItem(productId);
        cartRepository.save(cart);    //explicitly triggers a flush to the database to reflect the changes
    }
    public void clearCart(UUID cartId) {
        Cart cart = cartRepository.findWithItemsById(cartId).orElse(null);
        if (cart == null)
            throw new CartNotFoundException();

        cart.clear();
        cartRepository.save(cart);
    }
}
/*
    Why we didn't use CartItemRepository?
    Domain-Driven Design (DDD) approach where CartItem is a dependent entity (or value object)
    that does not have an independent lifecycle—it always belongs to a Cart. Let’s go carefully,
    question by question.
    In DDD, if an entity like CartItem cannot exist without a Cart, you should manage it through
    the aggregate root (Cart).

    This avoids having CartItemRepository and ensures all changes go through the Cart aggregate,
    which enforces business rules consistently.
    You don’t save a CartItem alone; the Cart decides what happens to its items.
    So conceptually, what he taught is DDD correct.

    Aggregate Root Concept
    Aggregate Root: In DDD, an aggregate root is the main entity that controls the
    lifecycle of its related entities (children).
    Child entities (like CartItem) cannot exist independently outside the aggregate root.

    In our case:
    Cart → Aggregate Root
    CartItem → Dependent entity
    Rule: Always manipulate children through the aggregate root (Cart), not directly via a
    repository for the child.
*/