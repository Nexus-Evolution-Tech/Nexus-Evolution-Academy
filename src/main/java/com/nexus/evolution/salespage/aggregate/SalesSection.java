package com.nexus.evolution.salespage.aggregate;

import com.nexus.evolution.salespage.SalesPage;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class SalesSection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private SalesSectionType type;

    private Integer position; // ordem na página

    @ManyToOne
    private SalesPage salesPage;

    @Lob
    private String content; // JSON estruturado
}
