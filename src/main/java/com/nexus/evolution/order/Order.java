package com.nexus.evolution.order;

import java.time.LocalDateTime;

import com.nexus.evolution.offer.Offer;
import com.nexus.evolution.product.Product;
import com.nexus.evolution.pricing.PricingPlan;
import com.nexus.evolution.user.User;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "orders") //Order é palavra reservada do SQL
@Getter
@Setter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private User user;

    @ManyToOne(optional = false)
    private Product product;

    @ManyToOne(optional = false)
    private Offer offer;

    @ManyToOne(optional = false)
    private PricingPlan pricingPlan;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private String gatewayReferenceId; // id do pagamento no gateway

    private LocalDateTime createdAt;
}
