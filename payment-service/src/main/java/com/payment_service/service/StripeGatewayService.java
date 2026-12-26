package com.payment_service.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.payment_service.dto.PaymentIntentRequest;
import com.payment_service.dto.PaymentIntentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class StripeGatewayService {

    private static final Logger log = LoggerFactory.getLogger(StripeGatewayService.class);

    @Value("${stripe.api.key:}")
    private String stripeApiKey;

    private final RestClient restClient = RestClient.create("https://api.stripe.com");
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Creates a Stripe PaymentIntent in test mode.
     * Calls the real Stripe API when STRIPE_SECRET_KEY is configured; otherwise returns a simulated test-mode intent.
     */
    public PaymentIntentResponse createPaymentIntent(PaymentIntentRequest request) {
        String currency = (request.currency() == null || request.currency().isBlank()) ? "inr" : request.currency().toLowerCase();

        if (stripeApiKey != null && !stripeApiKey.isBlank()) {
            long amountInSmallestUnit = request.amount().multiply(BigDecimal.valueOf(100)).longValue();
            MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
            form.add("amount", String.valueOf(amountInSmallestUnit));
            form.add("currency", currency);
            form.add("automatic_payment_methods[enabled]", "true");
            if (request.orderId() != null) {
                form.add("metadata[orderId]", String.valueOf(request.orderId()));
            }

            String raw = restClient.post()
                    .uri("/v1/payment_intents")
                    .header("Authorization", "Bearer " + stripeApiKey)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(String.class);

            try {
                JsonNode json = objectMapper.readTree(raw);
                return new PaymentIntentResponse(
                        json.path("id").asText(),
                        json.path("client_secret").asText(),
                        json.path("status").asText(),
                        request.amount(),
                        "STRIPE_TEST_API"
                );
            } catch (Exception e) {
                throw new IllegalStateException("Failed to parse Stripe PaymentIntent response", e);
            }
        }

        String mockId = "pi_test_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        String mockSecret = mockId + "_secret_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        log.info("Stripe key not set; created simulated test PaymentIntent {}", mockId);
        return new PaymentIntentResponse(
                mockId,
                mockSecret,
                "requires_payment_method",
                request.amount(),
                "TEST_SIMULATED"
        );
    }
}
