package com.codewithmosh.store.payments;

import lombok.AllArgsConstructor;
import lombok.Getter;

//internal helper obj
@Getter
@AllArgsConstructor
public class CheckoutSession {
    private String sessionId;
    private String checkoutUrl;
}
