package com.nexus.evolution.payment;

import java.time.LocalDateTime;

import com.nexus.evolution.order.Order;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Order order;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;
    
    @Enumerated(EnumType.STRING)
    private PaymentMethod method; // ex: PIX, CREDIT_CARD, BILLET

    private LocalDateTime paidAt;
    
    private String gatewayReferenceId; // id do pagamento no gateway

    @Lob
    private String rawPayload; // JSON do webhook, para auditoria
}
