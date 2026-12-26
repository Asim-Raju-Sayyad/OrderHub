package com.payment_service.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.payment_service.dto.PaymentIntentRequest;
import com.payment_service.dto.PaymentIntentResponse;
import com.payment_service.dto.WebhookEventRequest;
import com.payment_service.entity.Payment;
import com.payment_service.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN','SELLER')")
    @PostMapping("/create-intent")
    public ResponseEntity<PaymentIntentResponse> createPaymentIntent(@RequestBody PaymentIntentRequest request) {
        return ResponseEntity.ok(paymentService.createPaymentIntent(request));
    }

    @PostMapping("/webhook")
    public ResponseEntity<String> handleWebhook(@RequestBody WebhookEventRequest event) throws JsonProcessingException {
        return ResponseEntity.ok(paymentService.handleWebhook(event));
    }

    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN','SELLER')")
    @GetMapping("/order/{orderId}")
    public ResponseEntity<Payment> getPaymentByOrderId(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.getPaymentByOrderId(orderId));
    }
}
