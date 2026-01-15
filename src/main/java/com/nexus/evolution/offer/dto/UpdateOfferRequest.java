package com.nexus.evolution.offer.dto;

public record UpdateOfferRequest(
	    String name,
	    Long pricingPlanId,
	    String bonusText,
	    String guaranteeText,
	    Boolean active
	) {}
