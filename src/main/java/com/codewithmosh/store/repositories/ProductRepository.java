package com.codewithmosh.store.repositories;

import com.codewithmosh.store.entities.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @EntityGraph(attributePaths = "category")
    List<Product> findByCategoryId(Byte CategoryId);    //No need for Query, it is extracted internally fro mthe naming convention

    @EntityGraph(attributePaths = "category")           //Force Join which is faster
    @Query("SELECT p FROM Product p")                   //We include the Query because the method name doesn't follow the naming convention for parsing
    List<Product> findAllWithCategory();
}

/*
    using findAll() in Product controller which is available inside JpaRepository causes 3 queries:
    select p1_0.id, ... from products p1_0
    select c1_0.id, ... from categories c1_0 where c1_0.id=?
    select c1_0.id, ... from categories c1_0 where c1_0.id=?

    Case of products with 2 categories => 3 queries
    It doesn't use Join by default which make it slower, we can force join by using
    custom findAllWithCategory which will result in single query faster:

    Hibernate: select p1_0.id,c1_0.id,c1_0.name,p1_0.description,p1_0.name,p1_0.price from products p1_0 left join categories c1_0 on c1_0.id=p1_0.category_id
 */