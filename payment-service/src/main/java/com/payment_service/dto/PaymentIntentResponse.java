package com.payment_service.dto;

import java.math.BigDecimal;

public record PaymentIntentResponse(
        String paymentIntentId,
        String clientSecret,
        String status,
        BigDecimal amount,
        String mode
) {
}
