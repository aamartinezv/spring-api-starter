package com.codewithmosh.store.repositories;

import com.codewithmosh.store.entities.Order;
import com.codewithmosh.store.entities.Profile;
import com.codewithmosh.store.entities.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = "items.product")                          //to eagerly load the items in Order and the products of its items, note: The core reason we need to specify items.product instead of just items is because @EntityGraph only eagerly loads the relationships you explicitly name, and it does so recursively down the path you specify, even though Product inside ItemsOrder is eager by default (ManyToOne)
    @Query("SELECT o FROM Order o where o.customer = :customer")            //Query is redundant, without it Hibernate will generate it internally using the naming convention
    List<Order> getOrdersByCustomer(@Param("customer") User currentUser);

    List<Order> findAllByCustomer(User currentUser);                        //the getAllByCustomer method is faster, it performs eager loading to the collection of items so it will use join instead of many separate queries because collection items (OneToMany) is lazy by default

    @EntityGraph(attributePaths = "items.product")
    @Query("SELECT o FROM Order o WHERE o.id = :orderId")                   //Query is redundant, naming convention is enough, note: 'byId' is mandatory
    Optional<Order> getOrderById(@Param("orderId") Long orderId);
}
