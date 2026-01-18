package com.nexus.evolution.order.dto;

import com.nexus.evolution.order.OrderStatus;

public record OrderResponse(
	    Long id,
	    OrderStatus status,
	    Long userId,
	    Long productId,
	    Long offerId,
	    Long pricingPlanId,
	    String gatewayReferenceId
	) {}

