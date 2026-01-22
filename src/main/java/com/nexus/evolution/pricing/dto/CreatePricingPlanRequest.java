package com.nexus.evolution.pricing.dto;

import java.math.BigDecimal;

public record CreatePricingPlanRequest(
		String name,
		String description,
	    BigDecimal price,
	    Integer installments,
	    String currency,
	    Integer billingInterval,
	    Integer trialDays
	) {}

