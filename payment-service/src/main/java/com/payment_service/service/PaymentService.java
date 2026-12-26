package com.payment_service.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.payment_service.dto.PaymentIntentRequest;
import com.payment_service.dto.PaymentIntentResponse;
import com.payment_service.dto.PaymentProcessDTO;
import com.payment_service.dto.PaymentRequestDTO;
import com.payment_service.dto.WebhookEventRequest;
import com.payment_service.entity.Payment;
import com.payment_service.entity.PaymentStatus;
import com.payment_service.repository.PaymentRepository;
import com.payment_service.utils.MqUtil;
import com.payment_service.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    @Value("${oh.email.payment.queue}")
    String paymentEmail;

    @Autowired
    PaymentRepository paymentRepository;

    @Autowired
    Utils utils;

    @Autowired
    MqUtil mqUtil;

    @Autowired
    StripeGatewayService stripeGatewayService;

    public String updatePayment(PaymentProcessDTO paymentProcessDTO) throws JsonProcessingException {
        PaymentIntentResponse intent = stripeGatewayService.createPaymentIntent(
                new PaymentIntentRequest(
                        paymentProcessDTO.orderId(),
                        paymentProcessDTO.amount(),
                        "inr",
                        paymentProcessDTO.customerEmail()
                )
        );

        String transactionId = generateTransactionId(paymentProcessDTO);
        Payment payment = new Payment();
        payment.setOrderId(paymentProcessDTO.orderId());
        payment.setTransactionId(transactionId);
        payment.setGatewayPaymentId(intent.paymentIntentId());
        payment.setCustomerEmail(paymentProcessDTO.customerEmail());
        payment.setTotalAmount(paymentProcessDTO.amount());
        payment.setPaymentStatus(PaymentStatus.SUCCESS);

        log.info("Payment processed via {} (intent={})", intent.mode(), intent.paymentIntentId());

        paymentRepository.save(payment);

        PaymentRequestDTO paymentRequestDTO = new PaymentRequestDTO(
                paymentProcessDTO.customerEmail(),
                payment.getPaymentStatus(),
                payment.getTotalAmount()
        );

        mqUtil.send(paymentEmail, paymentRequestDTO);

        return "SUCCESS";
    }

    public PaymentIntentResponse createPaymentIntent(PaymentIntentRequest request) {
        PaymentIntentResponse response = stripeGatewayService.createPaymentIntent(request);

        Payment payment = new Payment();
        payment.setOrderId(request.orderId());
        payment.setTransactionId("OHP" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + request.orderId());
        payment.setGatewayPaymentId(response.paymentIntentId());
        payment.setCustomerEmail(request.customerEmail());
        payment.setTotalAmount(request.amount());
        payment.setPaymentStatus(PaymentStatus.PENDING);
        paymentRepository.save(payment);

        return response;
    }

    public String handleWebhook(WebhookEventRequest event) throws JsonProcessingException {
        Payment payment = paymentRepository.findByGatewayPaymentId(event.paymentIntentId())
                .orElseThrow(() -> new IllegalArgumentException("Payment not found for intent: " + event.paymentIntentId()));

        PaymentStatus newStatus = switch (event.type()) {
            case "payment_intent.succeeded" -> PaymentStatus.SUCCESS;
            case "payment_intent.payment_failed" -> PaymentStatus.FAILURE;
            default -> payment.getPaymentStatus();
        };

        payment.setPaymentStatus(newStatus);
        paymentRepository.save(payment);

        if (payment.getCustomerEmail() != null && (newStatus == PaymentStatus.SUCCESS || newStatus == PaymentStatus.FAILURE)) {
            mqUtil.send(paymentEmail, new PaymentRequestDTO(
                    payment.getCustomerEmail(),
                    newStatus,
                    payment.getTotalAmount()
            ));
        }

        return "Webhook processed: " + newStatus;
    }

    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepository.findFirstByOrderIdOrderByIdDesc(orderId)
                .orElseThrow(() -> new IllegalArgumentException("No payment found for orderId: " + orderId));
    }

    private String generateTransactionId(PaymentProcessDTO paymentProcessDTO) {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "OHP" + timestamp + paymentProcessDTO.orderId();
    }
}
