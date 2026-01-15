package com.nexus.evolution.pricing;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nexus.evolution.pricing.dto.CreatePricingPlanRequest;
import com.nexus.evolution.pricing.dto.PricingPlanResponse;
import com.nexus.evolution.pricing.dto.UpdatePricingPlanRequest;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/pricing-plans")
@Tag(name = "Planos de Preços", description = "Endpoint para gerenciar os Planos de Preços")
public class PricingPlanController {

    private final PricingPlanService pricingService;

    public PricingPlanController(PricingPlanService pricingService) {
        this.pricingService = pricingService;
    }

    @PostMapping
    public Long create(@RequestBody CreatePricingPlanRequest dto) {
        return pricingService.create(dto);
    }

    @PutMapping("/{id}")
    public Long update(@PathVariable Long id, @RequestBody UpdatePricingPlanRequest dto) {
        return pricingService.update(id, dto);
    }

    @GetMapping("/{id}")
    public PricingPlanResponse get(@PathVariable Long id) {
        return pricingService.findById(id);
    }

    @GetMapping
    public List<PricingPlanResponse> getAll() {
        return pricingService.findAll();
    }
}
