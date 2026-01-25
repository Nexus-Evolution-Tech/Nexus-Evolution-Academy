package com.nexus.evolution.pricing;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nexus.evolution.payment.PaymentStatus;
import com.nexus.evolution.pricing.dto.CreatePricingPlanRequest;
import com.nexus.evolution.pricing.dto.PricingPlanResponse;
import com.nexus.evolution.pricing.dto.UpdatePricingPlanRequest;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/pricing-plans")
@Tag(name = "Planos de Preços", description = "Endpoint para gerenciar os Planos de Preços")
public class PricingPlanController {

    private final PricingPlanService pricingService;

    public PricingPlanController(PricingPlanService pricingService) {
        this.pricingService = pricingService;
    }
    
    @PostMapping("/recurrence/{recurrence}/billingIntervalUnit/{billingIntervalUnit}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Long> create(
		@Parameter(description = "Recorrência do pagamento", schema = @Schema(implementation = Recurrence.class))
        @PathVariable("recurrence") Recurrence recurrence,
        @Parameter(description = "Intervalo de Cobrança", schema = @Schema(implementation = BillingIntervalUnit.class))
        @PathVariable("billingIntervalUnit") BillingIntervalUnit billingIntervalUnit,
    	@RequestBody CreatePricingPlanRequest dto
    ) {
        Long id = pricingService.create(dto, recurrence, billingIntervalUnit);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }
    
    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Long> update(
    	@PathVariable Long id,
    	@RequestBody UpdatePricingPlanRequest dto
    ) {
        pricingService.update(id, dto);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PricingPlanResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(pricingService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<PricingPlanResponse>> getAll() {
        return ResponseEntity.ok(pricingService.findAll());
    }
}
