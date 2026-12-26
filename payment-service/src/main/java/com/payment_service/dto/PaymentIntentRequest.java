package com.payment_service.dto;

import java.math.BigDecimal;

public record PaymentIntentRequest(
        Long orderId,
        BigDecimal amount,
        String currency,
        String customerEmail
) {
}
