package com.nexus.evolution.pricing.dto;

import java.math.BigDecimal;

public record UpdatePricingPlanRequest(
	    BigDecimal price,
	    Integer installments,
	    String currency,
	    Boolean active
	) {}

