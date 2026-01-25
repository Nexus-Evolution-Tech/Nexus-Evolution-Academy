package com.nexus.evolution.payment;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.nexus.evolution.payment.dto.CreatePaymentRequest;
import com.nexus.evolution.product.ProductType;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("api/v1/payments")
@Tag(name = "Pagamentos", description = "Endpoint para gerenciar pagamentos com Stripe")
@PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping("/method/{method}")
    public Long create(
		@Parameter(description = "Método de pagamento", schema = @Schema(implementation = PaymentMethod.class))
        @PathVariable("method") PaymentMethod method,
    	@RequestBody CreatePaymentRequest dto
    ) {
        return service.create(dto, method, "{}"); // rawPayload vazio se não houver webhook
    }

    // Endpoint que o gateway chama (webhook)
    @PostMapping("/webhook/{paymentId}/status/{status}")
    public void webhook(
            @PathVariable Long paymentId,
            @RequestBody String payload,
            @Parameter(description = "Status do pagamento", schema = @Schema(implementation = PaymentStatus.class))
            @PathVariable("status") PaymentStatus status,
            @RequestParam String gatewayReferenceId
    ) {
    	if (status == PaymentStatus.PAID) {
    	    service.markAsPaid(paymentId, gatewayReferenceId);
    	} else if (status == PaymentStatus.FAILED) {
    	    service.markAsFailed(paymentId);
    	}
    }
}
