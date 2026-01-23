package com.nexus.evolution.pricing;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.pricing.dto.CreatePricingPlanRequest;
import com.nexus.evolution.pricing.dto.PricingPlanResponse;
import com.nexus.evolution.pricing.dto.UpdatePricingPlanRequest;
import com.nexus.evolution.shared.exception.ResourceNotFoundException;

import lombok.AllArgsConstructor;

@Service
public class PricingPlanService {
	private PricingPlanRepository pricingRepository;
	
	public PricingPlanService(PricingPlanRepository pricingRepository) {
        this.pricingRepository = pricingRepository;
    }
	
	@Transactional
	public Long create(CreatePricingPlanRequest dto, Recurrence recurrence, BillingIntervalUnit billingIntervalUnit) {
		PricingPlan plan = new PricingPlan();
		plan.setName(dto.name());
		plan.setDescription(dto.description());
		plan.setPrice(dto.price());
		plan.setInstallments(dto.installments());
		plan.setRecurrence(recurrence);
		plan.setCurrency(dto.currency());
		plan.setBillingIntervalUnit(billingIntervalUnit);
		plan.setTrialDays(dto.trialDays());
		return pricingRepository.save(plan).getId();
	}
	
	@Transactional
	public Long update(Long id, UpdatePricingPlanRequest dto) {
		PricingPlan plan = findPricinPlan(id);
		if (dto.name() != null) plan.setName(dto.name());
		if (dto.description() != null) plan.setDescription(dto.description());
		if (dto.active() != null) plan.setActive(dto.active());
		
		return pricingRepository.save(plan).getId();
	}
	
	@Transactional(readOnly = true)
	public PricingPlanResponse findById(Long id) {
		PricingPlan plan = findPricinPlan(id);
		
		return mapToResponse(plan);
	}
	
	@Transactional(readOnly = true)
	public List<PricingPlanResponse> findAll() {
		return pricingRepository.findAll().stream().map(this::mapToResponse).toList();
	}
	
	private PricingPlanResponse mapToResponse(PricingPlan plan) {
		return new PricingPlanResponse(
				plan.getId(),
				plan.getName(),
				plan.getDescription(),
	            plan.getPrice(),
	            plan.getInstallments(),
	            plan.getRecurrence(),
	            plan.getCurrency(),
	            plan.getBillingInterval(),
				plan.getBillingIntervalUnit(),
				plan.getTrialDays(),
	            plan.getActive(),
	            plan.getCreatedAt(),
	            plan.getUpdatedAt()
	        );
	}
	
	private PricingPlan findPricinPlan(Long id){
    	return pricingRepository.findById(id)
    			.orElseThrow(() -> new ResourceNotFoundException("Plano de Preço", id));
    }
}
