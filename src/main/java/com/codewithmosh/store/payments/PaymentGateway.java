package com.codewithmosh.store.payments;

import com.codewithmosh.store.orders.Order;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;

import java.util.Optional;

public interface PaymentGateway {
    CheckoutSession createCheckoutSession(Order order) throws StripeException; //instead of returning a String url, we put it inside an object called CheckoutSession so when the session is created, we create this obj with the checkout url so we can return it to the client
    Optional<PaymentResult> parseWebhookRequest(WebhookRequest webhookRequest) throws SignatureVerificationException;
}

/*
parseWebhookRequest: Optional because it returns many different Object type like Session, PaymentIntent, ... see the implementation

We can create different implementations of this interface, we can create implementation of stripe
like in our case and in the future, if we decide to switch to PayPal, we can create a new implementation
for that without affect the stripe impl
*/
