package com.nexus.evolution.order;

public enum OrderStatus {
    CREATED,            // pedido criado, checkout iniciado
    AWAITING_PAYMENT,   // aguardando pagamento (boleto/pix/cartão)
    
    PAID,               // pagamento confirmado
    
    FAILED,             // tentativa de pagamento falhou
    CANCELED,           // cancelado pelo usuário ou sistema
    
    REFUND_REQUESTED,   // estorno solicitado
    REFUNDED            // estorno concluído
}

