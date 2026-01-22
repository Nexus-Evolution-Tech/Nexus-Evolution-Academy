package com.nexus.evolution.offer.dto;

import java.time.LocalDateTime;

import com.nexus.evolution.offer.OfferStatus;

public record OfferResponse(
	    Long id,
	    String name,
	    Long productId,
	    Long pricingPlanId,
	    String bonusText,
	    String guaranteeText,
	    OfferStatus status,
	    LocalDateTime startsAt,
	    LocalDateTime endsAt
	) {}
