package com.nexus.evolution.payment.dto;

import java.time.LocalDateTime;

import com.nexus.evolution.payment.PaymentMethod;
import com.nexus.evolution.payment.PaymentStatus;

public record PaymentResponse(
	    Long id,
	    Long orderId,
	    PaymentStatus status,
	    PaymentMethod method,
	    LocalDateTime paidAt
	) {}

