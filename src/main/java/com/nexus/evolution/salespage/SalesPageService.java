package com.nexus.evolution.salespage;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.product.ProductRepository;
import com.nexus.evolution.salespage.aggregate.SalesSection;
import com.nexus.evolution.salespage.dto.CreateSalesPageRequest;
import com.nexus.evolution.salespage.dto.SalesPageResponse;
import com.nexus.evolution.salespage.dto.SalesSectionResponse;

@Service
public class SalesPageService {

    private final SalesPageRepository salesPageRepository;
    private final ProductRepository productRepository;

    public SalesPageService(SalesPageRepository salesPageRepository,
                            ProductRepository productRepository) {
        this.salesPageRepository = salesPageRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Long create(CreateSalesPageRequest dto) {
        SalesPage page = new SalesPage();
        page.setSlug(dto.slug());
        page.setActive(true);

        if (dto.productId() != null) {
            page.setProduct(productRepository.findById(dto.productId()).orElseThrow());
        }

        return salesPageRepository.save(page).getId();
    }
    
    @Transactional(readOnly = true)
    public SalesPageResponse findBySlug(String slug) {
        SalesPage page = salesPageRepository.findBySlugAndActiveTrue(slug)
            .orElseThrow();

        List<SalesSectionResponse> sections = page.getSections().stream()
            .sorted(Comparator.comparing(SalesSection::getPosition))
            .map(this::mapSection)
            .toList();

        return new SalesPageResponse(
            page.getId(),
            page.getSlug(),
            page.getActive(),
            sections
        );
    }

    private SalesSectionResponse mapSection(SalesSection section) {
        return new SalesSectionResponse(
            section.getType(),
            section.getPosition(),
            section.getContent()
        );
    }
}

