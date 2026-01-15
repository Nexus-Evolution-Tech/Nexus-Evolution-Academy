package com.nexus.evolution.offer.dto;

public record CreateOfferRequest(
	    String name,
	    Long productId,
	    Long pricingPlanId,
	    String bonusText,
	    String guaranteeText
	) {}

