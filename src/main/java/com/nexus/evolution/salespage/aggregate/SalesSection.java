package com.nexus.evolution.salespage.aggregate;

import com.nexus.evolution.salespage.SalesPage;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "sales_section",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_sales_page_position",
            columnNames = { "sales_page_id", "position" }
        )
    },
    indexes = {
        @Index(name = "idx_sales_page", columnList = "sales_page_id"),
        @Index(name = "idx_sales_page_position", columnList = "sales_page_id, position")
    }
)
@Getter
@Setter
@NoArgsConstructor
public class SalesSection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ========================
    // Tipo da seção
    // ========================

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private SalesSectionType type;

    // ========================
    // Ordem na página (única por SalesPage)
    // ========================

    @Column(nullable = false)
    private Integer position;

    // ========================
    // Relacionamento
    // ========================

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "sales_page_id", nullable = false)
    private SalesPage salesPage;

    // ========================
    // Conteúdo
    // ========================

    @Lob
    @Column(nullable = false)
    private String content; // JSON estruturado

    // ========================
    // Construtor de domínio
    // ========================

    public SalesSection(
            SalesSectionType type,
            Integer position,
            SalesPage salesPage,
            String content
    ) {
        this.type = type;
        this.position = position;
        this.salesPage = salesPage;
        this.content = content;
    }

    // ========================
    // Métodos de domínio
    // ========================

    public void changeContent(String content) {
        this.content = content;
    }

    public void changePosition(Integer position) {
        this.position = position;
    }
}
