package com.codewithmosh.store.carts;

import com.codewithmosh.store.common.exceptions.ProductNotFoundException;
import com.codewithmosh.store.products.Product;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Cart {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @Column(name = "created_at", insertable = false, updatable = false) //managed by DB
    private LocalDate createdAt;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.MERGE, orphanRemoval = true)
    @OrderBy("id ASC")   // ensures CartItems are fetched in ascending order by id (ORDER BY is added to the Query)
    private Set<CartItem> items = new LinkedHashSet<>();

    public BigDecimal getTotalPrice() {
        BigDecimal totalPrice = BigDecimal.ZERO;
        for (CartItem item: items)
            totalPrice = totalPrice.add(item.getTotalPrice());

        return totalPrice;
    }

    public CartItem getItem(Long productId) {
        return this.items.stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst().orElseThrow(ProductNotFoundException::new);
    }

    //if Product already exists (We found it inside CartItem) then we need to update the quantity
    public CartItem addItem(Product product) {
        CartItem cartItem = this.getItem(product.getId());
        if (cartItem != null)
            cartItem.setQuantity(cartItem.getQuantity() + 1);

        else {
            cartItem = new CartItem();
            cartItem.setProduct(product);
            cartItem.setQuantity(1);
            cartItem.setCart(this);
            this.items.add(cartItem);  //NOT OPTIONAL because we are saving from parent the inverse side: cartRepository.save(cart); and this is possible because we are using cascade MERGE but for this to work, we need to add it to the collection, but if we save using the owner side cart item which is not recommended in this case because it is a sub resource, adding to the collection is optional but for best proactive we must always upadte both side
        }
        return cartItem;
    }

    public void removeItem(Long productId) {
        CartItem cartItem = getItem(productId);
        if (cartItem != null) {
            items.remove(cartItem); //see orphanRemoval
            cartItem.setCart(null); //optional
        }
    }

    public void clear() {
        items.clear();
    }
    public boolean isEmpty() {
        return items.isEmpty();
    }
}
/*
IMPORTANT NOTE:

1) cascade = CascadeType.REMOVE

If you delete a parent entity from the db (for example using a repository delete()),
Hibernate will also delete all its children from the database.

Trigger:
orderRepository.delete(order);

Effect:
Parent → deleted from db
Children → deleted from db

2) orphanRemoval = true

If a child entity is removed from the parent’s collection,
Hibernate will delete that child from the database at the same time.

Example:
@OneToMany(mappedBy = "cart", orphanRemoval = true)
private Set<CartItem> items = new LinkedHashSet<>();

Trigger:
cart.getItems().remove(item);

Effect:
Child → deleted from db
Parent → unchanged
------------------------------------------------------------------------------------
Important note (common pitfall)
orderItemRepository.delete(item);

❌ does not trigger orphanRemoval
❌ does not affect the parent
orphanRemoval ONLY works when you manipulate the parent’s collection.

*/
/*
    CartItem cartItem = cart.getItems().stream().filter(item -> item.getProduct().getId().equals(product.getId())).findFirst().orElse(null);
    The above logic is used in 2 methods in the cart controller, we need to put it in a single place
    the best place to put it is here because of the following principle:

    INFORMATION EXPERT PRINCIPLE: Assign the responsibility to the class that has the necessary data to do the job.
*/
/*
    When we save a Parent object, the children are not saved in the db, so we need to do .save()
    On child (owner) side, but we can change this behavior by using cascade PERSIST or MERGE
    when we have a record that is new OR can exists, but we are changing its fields liek quantity
    - PERSIST = only for new children.
    - MERGE = works for both new and existing children (insert or update).

    orphanRemoval = true: If a child entity is no longer referenced by its parent (removed from the parent’s collection)
    it should automatically be deleted from the database
*/