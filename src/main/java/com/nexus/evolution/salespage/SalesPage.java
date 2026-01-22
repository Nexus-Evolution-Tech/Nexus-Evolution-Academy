package com.nexus.evolution.salespage;

import java.time.OffsetDateTime;
import java.util.List;

import com.nexus.evolution.product.Product;
import com.nexus.evolution.salespage.aggregate.SalesSection;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "sales_page",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"slug", "version"})
    }
)
@Getter
@Setter
@NoArgsConstructor
public class SalesPage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ========================
    // Identidade pública
    // ========================

    @Column(nullable = false)
    private String slug;

    @Column(nullable = false)
    private String title;

    // ========================
    // SEO básico (obrigatório)
    // ========================

    @Column(name = "meta_title", length = 120)
    private String metaTitle;

    @Column(name = "meta_description", length = 255)
    private String metaDescription;

    // ========================
    // Controle de versão
    // ========================

    @Column(nullable = false)
    private Integer version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SalesPageStatus status; 
    // DRAFT | ACTIVE | ARCHIVED

    private OffsetDateTime publishedAt;

    // ========================
    // Relacionamento comercial
    // ========================

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private Product product;

    // ========================
    // Conteúdo
    // ========================

    @OneToMany(
        mappedBy = "salesPage",
        cascade = CascadeType.ALL,
        orphanRemoval = true
    )
    @OrderBy("position ASC")
    private List<SalesSection> sections;

    // ========================
    // Auditoria
    // ========================

    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;

    // ========================
    // Ciclo de vida
    // ========================

    @Column(nullable = false)
    private Boolean active = true;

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
    
    public boolean isArchived() {
        return this.status == SalesPageStatus.ARCHIVED;
    }

    public boolean isPublished() {
        return this.status == SalesPageStatus.ACTIVE;
    }

}
