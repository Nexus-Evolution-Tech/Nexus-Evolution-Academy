package com.nexus.evolution.payment;

public enum PaymentStatus {
    PENDING,    // aguardando confirmação do gateway
    PAID,       // confirmado
    FAILED,     // falha no pagamento
    REFUNDED,   // estornado
    CANCELED    // cancelado
}
