package com.payment_service.dto;

public record WebhookEventRequest(
        String type,
        String paymentIntentId
) {
}
