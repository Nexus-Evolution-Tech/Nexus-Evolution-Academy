package com.nexus.evolution.pricing;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "pricing_plan")
@Getter
@Setter
@NoArgsConstructor
public class PricingPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ========================
    // Identidade comercial
    // ========================

    @Column(nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    // ========================
    // Preço (imutável)
    // ========================

    @Column(nullable = false, precision = 10, scale = 2, updatable = false)
    private BigDecimal price;

    @Column(nullable = false, length = 3)
    private String currency; // BRL, USD

    // ========================
    // Pagamento
    // ========================

    @Column(nullable = false)
    private Integer installments; // ex: 12

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Recurrence recurrence; // NONE, MONTHLY, YEARLY

    @Column(name = "billing_interval")
    private Integer billingInterval; // ex: 1

    @Enumerated(EnumType.STRING)
    @Column(name = "billing_interval_unit")
    private BillingIntervalUnit billingIntervalUnit; // DAY, MONTH, YEAR

    @Column(name = "trial_days")
    private Integer trialDays = 0;

    // ========================
    // Ciclo de vida
    // ========================

    @Column(nullable = false)
    private Boolean active = true;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;

    // ========================
    // Callbacks JPA
    // ========================

    @PrePersist
    protected void onCreate() {
        this.createdAt = OffsetDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }
}
