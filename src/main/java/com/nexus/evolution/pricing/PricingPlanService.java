package com.nexus.evolution.pricing;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.pricing.dto.CreatePricingPlanRequest;
import com.nexus.evolution.pricing.dto.PricingPlanResponse;
import com.nexus.evolution.pricing.dto.UpdatePricingPlanRequest;

import lombok.AllArgsConstructor;

@Service
public class PricingPlanService {
	private PricingPlanRepository pricingRepository;
	
	public PricingPlanService(PricingPlanRepository pricingRepository) {
        this.pricingRepository = pricingRepository;
    }
	
	@Transactional
	public Long create(CreatePricingPlanRequest dto, Recurrence recurrence) {
		PricingPlan plan = new PricingPlan();
		plan.setPrice(dto.price());
		plan.setInstallments(dto.installments());
		plan.setRecurrence(recurrence);
		plan.setCurrency(dto.currency());
		return pricingRepository.save(plan).getId();
	}
	
	@Transactional
	public Long update(Long id, UpdatePricingPlanRequest dto, Recurrence recurrence) {
		PricingPlan plan = pricingRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("PricingPlan não encontrado"));
		if (dto.price() != null) plan.setPrice(dto.price());
		if (dto.installments() != null) plan.setInstallments(dto.installments());
		plan.setRecurrence(recurrence);
		if (dto.currency() != null) plan.setCurrency(dto.currency());
		if (dto.active() != null) plan.setActive(dto.active());
		
		return pricingRepository.save(plan).getId();
	}
	
	@Transactional(readOnly = true)
	public PricingPlanResponse findById(Long id) {
		PricingPlan plan = pricingRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("PricingPlan não encontrado"));
		
		return mapToResponse(plan);
	}
	
	@Transactional(readOnly = true)
	public List<PricingPlanResponse> findAll() {
		return pricingRepository.findAll().stream().map(this::mapToResponse).toList();
	}
	
	private PricingPlanResponse mapToResponse(PricingPlan plan) {
		return new PricingPlanResponse(
				plan.getId(),
	            plan.getPrice(),
	            plan.getInstallments(),
	            plan.getRecurrence(),
	            plan.getCurrency(),
	            plan.getActive()
	        );
	}
}
