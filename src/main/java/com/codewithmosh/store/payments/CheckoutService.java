package com.codewithmosh.store.payments;

import com.codewithmosh.store.authentication.AuthService;
import com.codewithmosh.store.carts.*;
import com.codewithmosh.store.common.exceptions.CartEmptyException;
import com.codewithmosh.store.common.exceptions.CartNotFoundException;
import com.codewithmosh.store.orders.Order;
import com.codewithmosh.store.common.exceptions.OrderNotFoundException;
import com.codewithmosh.store.orders.OrderRepository;
import com.codewithmosh.store.payments.dto.CheckoutRequest;
import com.codewithmosh.store.payments.dto.CheckoutResponse;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import org.springframework.transaction.annotation.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CheckoutService {
    private final CartRepository cartRepository;
    private final AuthService authService;
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final PaymentGateway paymentGateway;

    @Transactional(rollbackFor = StripeException.class) //By default, Spring ONLY rolls back for: Unchecked exceptions (RuntimeException and subclasses) Errors (Error and subclasses)
    public CheckoutResponse checkout(CheckoutRequest request) throws StripeException {
        Cart cart = cartRepository.findWithItemsById(request.getCartId())       //we catch it inside the CheckoutController and return the corresponded ResponseEntity
                .orElseThrow(CartNotFoundException::new);

        if (cart.isEmpty())
            throw new CartEmptyException();

        //We could use Map Struct but this is less complex (Cart -> Order & CartItem -> OrderItem)
        Order order = Order.createFromCart(cart, authService.getCurrentUser());
        orderRepository.save(order);

        //CheckoutSession is a custom class created in this app
        CheckoutSession checkoutSession = paymentGateway.createCheckoutSession(order);
        cartService.clearCart(cart.getId());
        return new CheckoutResponse(order.getId(), checkoutSession.getSessionId(), checkoutSession.getCheckoutUrl());
        //orderRepository.delete(order); No need for it, @Transactional will do it (rollbacke) in case of failure. Delete order with its order_items but not clearing the cart so he can check out later in case of failure, I cannot use try catch only in CheckoutController because I cannot delete the order there in case of failure
    }

    @Transactional(rollbackFor = SignatureVerificationException.class)
    public void handleWebhookEvent(WebhookRequest webhookRequest) throws SignatureVerificationException {
        paymentGateway.parseWebhookRequest(webhookRequest)
                .ifPresent(paymentResult -> {
                    Order order = orderRepository.findById(paymentResult.orderId())
                            .orElseThrow(OrderNotFoundException::new);
                    order.setStatus(paymentResult.paymentStatus());
                    orderRepository.save(order);
                });
    }
}
