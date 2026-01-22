package com.nexus.evolution.pricing.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.nexus.evolution.pricing.BillingIntervalUnit;
import com.nexus.evolution.pricing.Recurrence;

public record PricingPlanResponse(
		Long id,
		String name,
		String description,
	    BigDecimal price,
	    Integer installments,
	    Recurrence recurrence,
	    String currency,
	    Integer billingInterval,
	    BillingIntervalUnit billingIntervalUnit,
	    Integer trialDays,
	    Boolean active,
	    OffsetDateTime createdAt,
	    OffsetDateTime updatedAt
	) {}

