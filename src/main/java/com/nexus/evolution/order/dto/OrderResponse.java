package com.nexus.evolution.order.dto;

import com.nexus.evolution.order.OrderStatus;

public record OrderResponse(
	    Long id,
	    OrderStatus status,
	    Long userId,
	    Long offerId,
	    String gatewayReferenceId
	) {}

