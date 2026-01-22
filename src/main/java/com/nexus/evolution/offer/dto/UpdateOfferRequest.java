package com.nexus.evolution.offer.dto;

import java.time.LocalDateTime;

public record UpdateOfferRequest(
	    String name,
	    Long pricingPlanId,
	    String bonusText,
	    String guaranteeText,
	    LocalDateTime startsAt,
	    LocalDateTime endsAt
	) {}
