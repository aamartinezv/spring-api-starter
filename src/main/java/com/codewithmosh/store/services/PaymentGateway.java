package com.codewithmosh.store.services;

import com.codewithmosh.store.entities.Order;

public interface PaymentGateway {
    CheckoutSession createCheckoutSession(Order order); //instead of returning a String url, we put it inside an object called CheckoutSession so when the session is created, we create this obj with the checkout url so we can return it to the client
}

/*
We can create different implementations of this interface, we can create implementation of stripe
like in our case and in the future, if we decide to switch to PayPal, we can create a new implementation
for that without affect the stripe impl
*/
