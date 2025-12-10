package com.codewithmosh.store.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "price")
    private BigDecimal price;

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "category_id")
    private Category category;
}

/*
    The Product entity in this scenario is the inverse side (or non-owning side).
    If you were to make the relationship bi-directional
    (meaning you wanted to access the users who wished a product from the product object itself),
    you would add a field to Product and use mappedBy:

    @ManyToMany(mappedBy = "favoriteProducts")
    private Set<User> usersWished = new HashSet<>();

    but in our case, it is not needed.
    Even without the mappedBy, the database schema will be created correctly, the owning side
    User is enough and from the generic type Product in User entity:
    private Set<Product> favoriteProducts = new HashSet<>();
    It knows which is the other table involved in the relationship ManyToMany
*/