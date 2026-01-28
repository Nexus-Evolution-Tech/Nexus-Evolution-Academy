package com.nexus.evolution.payment;

import com.nexus.evolution.payment.dto.CreatePaymentRequest;
import com.nexus.evolution.payment.dto.CreatePaymentResponse;
import com.stripe.exception.SignatureVerificationException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.net.Webhook;

import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
@Tag(name = "Pagamentos", description = "Endpoint para Gerenciar Pagamentos com Stripe")
public class PaymentController {

    private final PaymentService paymentService;

    @Value("${stripe.webhook.secret}")
    private String webhookSecret;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /* ================= ENDPOINT USADO PELO FRONTEND ================= */

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public CreatePaymentResponse create(
            @RequestBody CreatePaymentRequest request
    ) {
        return paymentService.createPayment(request);
    }

    /* ================= ENDPOINT USADO PELO STRIPE (WEBHOOK) ================= */

    @PostMapping("/webhook/stripe")
    public void webhook(
            @RequestBody String payload,
            @RequestHeader("Stripe-Signature") String signature
    ) {

        Event event;
        try {
            event = Webhook.constructEvent(
                    payload,
                    signature,
                    webhookSecret
            );
        } catch (SignatureVerificationException e) {
            throw new RuntimeException("Webhook Stripe inválido", e);
        }

        PaymentIntent intent = (PaymentIntent)
                event.getDataObjectDeserializer()
                        .getObject()
                        .orElseThrow();

        switch (event.getType()) {
            case "payment_intent.succeeded" ->
                    paymentService.handlePaymentSucceeded(intent, payload);

            case "payment_intent.payment_failed" ->
                    paymentService.handlePaymentFailed(intent, payload);

            case "payment_intent.canceled" ->
                    paymentService.handlePaymentCanceled(intent, payload);

            default -> {
                // ignora
            }
        }
    }
}
