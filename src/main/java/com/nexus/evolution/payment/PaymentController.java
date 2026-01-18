package com.nexus.evolution.payment;

import org.springframework.web.bind.annotation.*;

import com.nexus.evolution.payment.dto.CreatePaymentRequest;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("api/v1/payments")
@Tag(name = "Pagamentos", description = "Endpoint para gerenciar pagamentos com Stripe")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public Long create(@RequestBody CreatePaymentRequest dto) {
        return service.create(dto, "{}"); // rawPayload vazio se não houver webhook
    }

    // Endpoint que o gateway chama (webhook)
    @PostMapping("/webhook/{paymentId}")
    public void webhook(
            @PathVariable Long paymentId,
            @RequestBody String payload,
            @RequestParam String status,
            @RequestParam String gatewayReferenceId
    ) {
        if ("PAID".equalsIgnoreCase(status)) {
            service.markAsPaid(paymentId, gatewayReferenceId);
        } else if ("FAILED".equalsIgnoreCase(status)) {
            service.markAsFailed(paymentId);
        }
    }
}
