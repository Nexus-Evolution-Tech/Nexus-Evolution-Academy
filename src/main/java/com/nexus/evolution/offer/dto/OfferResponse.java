package com.nexus.evolution.offer.dto;

public record OfferResponse(
	    Long id,
	    String name,
	    Long productId,
	    Long pricingPlanId,
	    String bonusText,
	    String guaranteeText,
	    Boolean active
	) {}
