package com.nexus.evolution.offer.dto;

import java.time.LocalDateTime;

public record CreateOfferRequest(
	    String name,
	    Long productId,
	    Long pricingPlanId,
	    String bonusText,
	    String guaranteeText,
	    LocalDateTime startsAt,
	    LocalDateTime endsAt
	) {}

