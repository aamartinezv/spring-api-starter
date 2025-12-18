package com.codewithmosh.store.services;

import com.codewithmosh.store.entities.Order;
import com.codewithmosh.store.entities.OrderItem;
import com.codewithmosh.store.entities.PaymentStatus;
import com.codewithmosh.store.exceptions.PaymentException;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.model.checkout.Session;
import com.stripe.net.Webhook;
import com.stripe.param.checkout.SessionCreateParams;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class StripePaymentGateway implements PaymentGateway {

    @Value("${frontendUrl}")
    private String frontendUrl;

    @Value("${stripe.webhookSecretKey}")
    private String webhookSecret;

    @Override
    public CheckoutSession createCheckoutSession(Order order) {
        //Create a checkout session
        //To tell stripe what the user is paying for with all details and getting checkout url to send back to the client
        //With this url, the client can go to stripe and make the payment
        try {
            SessionCreateParams.Builder builder = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .setSuccessUrl(frontendUrl + "/checkout-success?orderId=" + order.getId())       //A page on our frontend app that Stripe just redirects the user’s browser to it after payment.
                    .setCancelUrl(frontendUrl + "/checkout-cancel")
                    .putMetadata("order_id", order.getId().toString())                              //used to update the status of order after receiving the response from stripe, note: This metadata is attached to the Checkout Session, not automatically to the underlying PaymentIntent, so we need the next to attach it to PaymentIntent also
                    .setPaymentIntentData(
                            SessionCreateParams.PaymentIntentData.builder()
                                    .putMetadata("order_id", order.getId().toString())              //To be saved in the metadata section inside stripe dashboard website. (https://dashboard.stripe.com/acct_1Sf2j0CsUtXIsbpa/test/payments/pi_3SfOn4CsUtXIsbpa0lYXoVJd) and also to attach it to the PaymentIntent so we can extract it when we cast to (PaymentIntent) in case of failure payment,
                                    .build()
                    );

            //Add order items to the builder but with brief details
            order.getItems().forEach(item -> {
                SessionCreateParams.LineItem lineItem = createLineItem(item);
                builder.addLineItem(lineItem);
            });

            SessionCreateParams sessionCreateParams = builder.build();
            Session session = Session.create(sessionCreateParams);          //The Session.create() method is an operation defined within the Stripe Java SDK. The SDK internally checks the globally set Stripe.apiKey and uses that key to authenticate the HTTPS request it sends to the Stripe API servers.
            return new CheckoutSession(session.getId(), session.getUrl());
        }
        catch (StripeException ex) {
            System.out.println(ex.getMessage());            //usually we save it on log
            throw new PaymentException(ex.getMessage());    //this will extend RuntimeException, it is unchecked, no need for throws in method, and we can catch it in controller using @ExceptionHandler
        }
    }

    @Override
    public Optional<PaymentResult> parseWebhookRequest(WebhookRequest webhookRequest) throws SignatureVerificationException {
        String payload = webhookRequest.payload();
        String signature = webhookRequest.header().get("stripe-signature");
        Event event = Webhook.constructEvent(payload, signature, webhookSecret);
        StripeObject stripeObject = event.getDataObjectDeserializer().getObject().orElseThrow(
                () -> new PaymentException("Could not deserialize Stripe event Check the SDK and API version.")
        );

        switch (event.getType()) {
            case "checkout.session.completed" -> {
                String orderId = ((Session) stripeObject).getMetadata().get("order_id");
                return Optional.of(new PaymentResult(Long.valueOf(orderId), PaymentStatus.PAID));
            }
            case "payment_intent.payment_failed" -> {
                String orderId = ((PaymentIntent) stripeObject).getMetadata().get("order_id");
                return Optional.of(new PaymentResult(Long.valueOf(orderId), PaymentStatus.FAILED));
            }
        }

        return Optional.empty();    //there are others returned type than the mentioned above.
    }

    private SessionCreateParams.LineItem createLineItem(OrderItem item) {
        return SessionCreateParams.LineItem.builder()
                .setQuantity(Long.valueOf(item.getQuantity()))
                .setPriceData(createPriceData(item))
                .build();
    }

    private SessionCreateParams.LineItem.PriceData createPriceData(OrderItem item) {
        return SessionCreateParams.LineItem.PriceData.builder()
                .setCurrency("USD")
                .setUnitAmountDecimal(item.getUnitPrice().multiply(BigDecimal.valueOf(100)))    //must be in cent
                .setProductData(createProductData(item))
                .build();
    }

    private SessionCreateParams.LineItem.PriceData.ProductData createProductData(OrderItem item) {
        return SessionCreateParams.LineItem.PriceData.ProductData.builder()
                .setName(item.getProduct().getName())
                .build();
    }
}
