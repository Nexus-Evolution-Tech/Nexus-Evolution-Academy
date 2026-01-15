package com.nexus.evolution.offer;

import com.nexus.evolution.product.Product;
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

    private String name; // Ex: "Oferta Black", "Oferta Principal"

    @ManyToOne(optional = false) // um produto tem muitas ofertas
    private Product product;

    @ManyToOne(optional = false) // um plano de preço tem muitas ofertas
    private PricingPlan pricingPlan;

    @Lob
    private String bonusText; // Bônus incluídos (JSON ou texto)

    @Lob
    private String guaranteeText; // Garantia oferecida (ex: 30 dias, 200% do dinheiro)

    private Boolean active = true;
}
