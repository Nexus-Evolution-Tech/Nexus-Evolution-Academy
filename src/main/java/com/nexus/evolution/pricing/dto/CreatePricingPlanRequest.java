package com.nexus.evolution.pricing.dto;

import java.math.BigDecimal;

public record CreatePricingPlanRequest(
	    BigDecimal price,
	    Integer installments,
	    String currency
	) {}

