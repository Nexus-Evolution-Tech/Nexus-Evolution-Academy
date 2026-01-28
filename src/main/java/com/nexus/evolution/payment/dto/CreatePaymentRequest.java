package com.nexus.evolution.payment.dto;

import com.nexus.evolution.payment.PaymentMethod;

public record CreatePaymentRequest(
        Long orderId,
        Long amount,          // em centavos
        PaymentMethod method  // CREDIT_CARD ou PIX
) {}
