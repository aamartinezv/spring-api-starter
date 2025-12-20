package com.codewithmosh.store.payments;

import com.codewithmosh.store.common.SecurityRules;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.stereotype.Component;

@Component
public class PaymentSecurityRules implements SecurityRules {

    @Override
    public void configure(AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry registry) {
        registry.
             requestMatchers(HttpMethod.POST, "/checkout/webhook").permitAll(); //to be accessible by stripe to send its response after payment otherwise stripe has to log in which does not make sense!!!
    }
}
