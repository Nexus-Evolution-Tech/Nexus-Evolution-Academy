package com.nexus.evolution.payment.dto;

public record CreatePaymentResponse(
        Long paymentId,
        String clientSecret
) {}
