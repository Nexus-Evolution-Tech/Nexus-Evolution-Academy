package com.nexus.evolution.order.dto;

import java.math.BigDecimal;

import com.nexus.evolution.order.OrderStatus;

public record OrderResponse(
	    Long id,
	    OrderStatus status,
	    Long userId,
	    Long offerId,
	    BigDecimal total
	) {}

