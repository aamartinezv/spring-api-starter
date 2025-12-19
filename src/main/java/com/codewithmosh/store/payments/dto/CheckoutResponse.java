package com.codewithmosh.store.payments.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CheckoutResponse {
    private Long orderId;
    private String sessionId;
    private String checkoutUrl; //used by the client to pay using stripe website with that url returned from the session in checkout service
}
