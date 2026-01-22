package com.nexus.evolution.offer;

import com.nexus.evolution.product.Product;

import java.time.LocalDateTime;

import com.nexus.evolution.pricing.PricingPlan;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Offer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private PricingPlan pricingPlan;

    @Lob
    private String bonusText;

    @Lob
    private String guaranteeText;

    @Enumerated(EnumType.STRING)
    private OfferStatus status;

    private LocalDateTime startsAt;
    private LocalDateTime endsAt;
}
