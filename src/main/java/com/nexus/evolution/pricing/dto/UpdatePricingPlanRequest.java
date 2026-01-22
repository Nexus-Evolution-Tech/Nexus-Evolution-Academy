package com.nexus.evolution.pricing.dto;

public record UpdatePricingPlanRequest(
	    String name,
	    String description,	
	    Boolean active
	) {}

