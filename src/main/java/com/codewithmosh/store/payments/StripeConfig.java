package com.codewithmosh.store.payments;

import com.stripe.Stripe;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

//We could also use ConfigurationProperties instead of @Value like in JwtConfig
@Configuration
public class StripeConfig {
    @Value("${stripe.secretKey}")
    private String secret;

    @PostConstruct
    public void init() {
        Stripe.apiKey = secret;
    }
}
