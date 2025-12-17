package com.codewithmosh.store.services;

import com.codewithmosh.store.dtos.CheckoutRequest;
import com.codewithmosh.store.dtos.CheckoutResponse;
import com.codewithmosh.store.entities.Cart;
import com.codewithmosh.store.entities.Order;
import com.codewithmosh.store.exceptions.CartEmptyException;
import com.codewithmosh.store.exceptions.CartNotFoundException;
import com.codewithmosh.store.exceptions.PaymentException;
import com.codewithmosh.store.repositories.CartRepository;
import com.codewithmosh.store.repositories.OrderRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@AllArgsConstructor
public class CheckoutService {
    private final CartRepository cartRepository;
    private final AuthService authService;
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final PaymentGateway paymentGateway;

    @Transactional
    public CheckoutResponse checkout(CheckoutRequest request) {
        Cart cart = cartRepository.findWithItemsById(request.getCartId()).orElse(null);
        if (cart == null)
            throw new CartNotFoundException();                              //we catch it inside the CheckoutController and return the corresponded ResponseEntity

        if (cart.isEmpty())
            throw new CartEmptyException();

        //We could use Map Struct but this is less complex (Cart -> Order & CartItem -> OrderItem)
        Order order = Order.createFromCart(cart, authService.getCurrentUser());
        orderRepository.save(order);

        try {
            //CheckoutSession is a custom class created in this app
            CheckoutSession checkoutSession = paymentGateway.createCheckoutSession(order);
            cartService.clearCart(cart.getId());
            return new CheckoutResponse(order.getId(), checkoutSession.getCheckoutUrl());
        }
        catch (PaymentException ex) {
            orderRepository.delete(order);                                  //Delete order with its order_items but not clearing the cart so he can check out later in case of failure, I cannot use try catch only in CheckoutController because I cannot delete the order there in case of failure
            throw ex;                                                       //catch it in the controller and handled by @ExceptionHandler
        }
    }
}
