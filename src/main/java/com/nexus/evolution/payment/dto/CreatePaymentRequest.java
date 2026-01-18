package com.nexus.evolution.payment.dto;

import com.nexus.evolution.payment.PaymentMethod;

public record CreatePaymentRequest(
	    Long orderId,
	    PaymentMethod method
	) {}

