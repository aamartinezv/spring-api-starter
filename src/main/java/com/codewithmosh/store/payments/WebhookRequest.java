package com.codewithmosh.store.payments;

import java.util.Map;

//internal helper obj
public record WebhookRequest(Map<String, String> header, String payload) {}
