package com.codewithmosh.store.payments;

import java.util.Map;

public record WebhookRequest(Map<String, String> header, String payload) {}
