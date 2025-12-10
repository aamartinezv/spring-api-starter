package com.codewithmosh.store.repositories;

import com.codewithmosh.store.entities.Cart;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CartRepository extends JpaRepository<Cart, UUID> {

    //No need for Query() here, the naming convention is still understandable by Hibernate
    @EntityGraph(attributePaths = "items.product")
    Optional<Cart> findWithItemsById(UUID cartId);
}
/*
    @GetMapping("/{cartId}")
    getCart()

    Cart cart = cartRepository.findById(cartId).orElse(null); (1)
    Cart cart = cartRepository.findWithItemsById(cartId).orElse(null); (2)

    (1) It works, but it does 2 separate query, one to find the cart, at that time the Set<CartItem> items
    are not loaded but are proxy object due to LAZY loading.
    When we call the getTotalPrice() which will iterate over the items, it will do another query
    to fetch all the cartItem for that cart, in that query there is join with product because
    for each cartItem, there is a project object loaded eagerly because it is ManyToOne, and
    with eager loading, it is ALWAYS using JOIN to load them at the same time not separate query
    like in LAZY when trigger the proxy.

    but in our case, we need them together, the cart + cartItem because most of the time,
    it doesn't make sense to hae the cart alone with the cartItem, so we can change the
    fetch strategy above the items to eager: fetch = FetchType.EAGER

    but there is a better solution, to use custom find method  findWithItemsById instead of the
    pre-defined one  findById and annotate it with @EntityGraph(attributePaths = "items.product")
    so the cart and cartItem and the product for each cartItem will be all loaded together using a single query
    with double join which is faster.

    That is why, we used (2) in getCart method in the controller, performance optimization
*/