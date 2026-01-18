package com.nexus.evolution.pricing.dto;

import java.math.BigDecimal;

import com.nexus.evolution.pricing.Recurrence;

public record PricingPlanResponse(
		Long id,
	    BigDecimal price,
	    Integer installments,
	    Recurrence recurrence,
	    String currency,
	    Boolean active
	) {}

