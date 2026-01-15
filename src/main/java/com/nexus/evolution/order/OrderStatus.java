package com.nexus.evolution.order;

public enum OrderStatus {
    PENDING,    // criado, aguardando pagamento
    PAID,       // pagamento confirmado
    CANCELED,   // cancelado (manual ou timeout)
    REFUNDED    // estornado
}
