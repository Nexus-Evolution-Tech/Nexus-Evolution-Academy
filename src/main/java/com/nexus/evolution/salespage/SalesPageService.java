package com.nexus.evolution.salespage;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.pricing.PricingPlan;
import com.nexus.evolution.pricing.dto.PricingPlanResponse;
import com.nexus.evolution.product.ProductRepository;
import com.nexus.evolution.salespage.aggregate.SalesSection;
import com.nexus.evolution.salespage.aggregate.SalesSectionRepository;
import com.nexus.evolution.salespage.aggregate.SalesSectionType;
import com.nexus.evolution.salespage.dto.CreateSalesPageRequest;
import com.nexus.evolution.salespage.dto.CreateSalesSectionRequest;
import com.nexus.evolution.salespage.dto.ReorderSalesSectionsRequest;
import com.nexus.evolution.salespage.dto.SalesPageResponse;
import com.nexus.evolution.salespage.dto.SalesSectionResponse;
import com.nexus.evolution.salespage.dto.UpdateSalesSectionRequest;
import com.nexus.evolution.shared.exception.BusinessException;

import jakarta.persistence.EntityManager;

@Service
public class SalesPageService {

    private final SalesPageRepository salesPageRepository;
    private final ProductRepository productRepository;
    private final SalesSectionRepository salesSectionRepository;
    private final EntityManager em;
    
    public SalesPageService(SalesPageRepository salesPageRepository,
                            ProductRepository productRepository,
                            SalesSectionRepository salesSectionRepository,
                            EntityManager em) {
        this.salesPageRepository = salesPageRepository;
        this.productRepository = productRepository;
        this.salesSectionRepository = salesSectionRepository;
        this.em = em;
    }
    
    @Transactional(readOnly = true)
	public List<SalesPageResponse> findAll() {
		return salesPageRepository.findAll().stream().map(this::mapToResponse).toList();
	}
    
    @Transactional(readOnly = true)
	public SalesPageResponse findById(Long id) {
		SalesPage page = salesPageRepository.findById(id)
				.orElseThrow(() -> new BusinessException("Página de Vendas não encontrada"));
		
		List<SalesSectionResponse> sections = page.getSections().stream()
	            .sorted(Comparator.comparing(SalesSection::getPosition))
	            .map(this::mapSection)
	            .toList();

		return mapToResponse(page, sections);
	}

    @Transactional
    public Long create(CreateSalesPageRequest dto) {
        SalesPage page = new SalesPage();
        page.setSlug(dto.slug());
        page.setTitle(dto.title());
        page.setMetaTitle(dto.metaTitle());
        page.setMetaDescription(dto.metaDescription());
        page.setVersion(dto.version());
        page.setActive(true);

        if (dto.productId() != null) {
            page.setProduct(productRepository.findById(dto.productId()).orElseThrow());
        }
        
        if (dto.productId() == null) {
            throw new BusinessException("Product é obrigatório");
        }
        
        page.setStatus(SalesPageStatus.DRAFT);

        return salesPageRepository.save(page).getId();
    }
    
    @Transactional
    public void publish(Long id) {
        SalesPage page = salesPageRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("SalesPage não encontrada"));

        if (page.getStatus() != SalesPageStatus.DRAFT) {
            throw new BusinessException("Apenas páginas em rascunho podem ser publicadas");
        }

        page.setStatus(SalesPageStatus.ACTIVE);
        page.setPublishedAt(OffsetDateTime.now());
    }
    
    @Transactional
    public void archive(Long id) {
        SalesPage page = salesPageRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("SalesPage não encontrada"));

        if (page.getStatus() != SalesPageStatus.ACTIVE) {
            throw new BusinessException("Apenas páginas ativas podem ser arquivadas");
        }

        page.setStatus(SalesPageStatus.ARCHIVED);
        page.setActive(false);
    }
    
    @Transactional(readOnly = true)
    public SalesPageResponse findBySlug(String slug) {
        SalesPage page = salesPageRepository.findBySlugAndActiveTrue(slug)
            .orElseThrow();

        List<SalesSectionResponse> sections = page.getSections().stream()
            .sorted(Comparator.comparing(SalesSection::getPosition))
            .map(this::mapSection)
            .toList();

        return mapToResponse(page, sections);
    }
    
    private SalesPageResponse mapToResponse(SalesPage page) {
        List<SalesSectionResponse> sections = page.getSections().stream()
                .sorted(Comparator.comparing(SalesSection::getPosition))
                .map(this::mapSection)
                .toList();

        return mapToResponse(page, sections);
    }
    
    private SalesPageResponse mapToResponse(SalesPage page, List<SalesSectionResponse> sections) {
    	return new SalesPageResponse(
                page.getId(),
                page.getSlug(),
                page.getTitle(),
                page.getMetaTitle(),
                page.getMetaDescription(),
                page.getVersion(),
                page.getProduct().getId(),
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
    
    @Transactional
    public void addSection(Long salesPageId, CreateSalesSectionRequest dto, SalesSectionType type) {
        SalesPage page = salesPageRepository.findById(salesPageId)
                .orElseThrow(() -> new BusinessException("SalesPage não encontrada"));

        if (page.getStatus() == SalesPageStatus.ARCHIVED) {
            throw new BusinessException("Não é possível alterar uma página arquivada");
        }

        SalesSection section = new SalesSection();
        section.setType(type);
        section.setContent(dto.content());
        section.setPosition(dto.position());
        
        section.setSalesPage(page);
        page.getSections().add(section);
    }

    @Transactional
    public void updateSection(Long salesPageId, Long sectionId, UpdateSalesSectionRequest dto) {
        SalesPage page = salesPageRepository.findById(salesPageId)
                .orElseThrow(() -> new BusinessException("SalesPage não encontrada"));

        if (page.isArchived() || page.isPublished()) {
            throw new BusinessException("Não é possível editar seções de páginas publicadas ou arquivadas");
        }

        SalesSection section = page.getSections().stream()
                .filter(s -> s.getId().equals(sectionId))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Seção não encontrada"));

        if (dto.content() != null) section.setContent(dto.content());
        if (dto.position() != null) {
            List<SalesSection> sections = page.getSections().stream()
                    .sorted(Comparator.comparingInt(s -> s.getPosition() == null ? Integer.MAX_VALUE : s.getPosition()))
                    .collect(Collectors.toList());

            sections.removeIf(s -> s.getId().equals(sectionId));
            int pos = Math.max(1, dto.position());
            pos = Math.min(pos, sections.size() + 1);
            sections.add(pos - 1, section);

            int idx = 1;
            for (SalesSection s : sections) {
                s.setPosition(idx++);
            }
            page.getSections().clear();
            page.getSections().addAll(sections);
        }
    }
    
    @Transactional
    public void deleteSection(Long salesPageId, Long sectionId) {
        SalesPage page = salesPageRepository.findById(salesPageId)
                .orElseThrow(() -> new BusinessException("SalesPage não encontrada"));

        if (page.isArchived() || page.isPublished()) {
            throw new BusinessException("Não é possível remover seções de páginas publicadas ou arquivadas");
        }

        SalesSection section = page.getSections().stream()
                .filter(s -> s.getId().equals(sectionId))
                .findFirst()
                .orElseThrow(() -> new BusinessException("Seção não encontrada"));

        page.getSections().remove(section);

        // cria a lista ordenada dos módulos restantes na ordem desejada
        List<SalesSection> ordered = page.getSections().stream()
                .sorted(Comparator.comparingInt(s -> s.getPosition() == null ? Integer.MAX_VALUE : s.getPosition()))
                .collect(Collectors.toList());

        // 1) atribui valores temporários únicos (negativos) para evitar colisões
        int tmpBase = -1_000_000;
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).setPosition(tmpBase - i);
        }
        // força os updates temporários no DB agora
        em.flush();

        // 2) atribui os índices finais 1..N
        for (int i = 0; i < ordered.size(); i++) {
            ordered.get(i).setPosition(i + 1);
        }
        em.flush();

        // 3) atualiza a coleção em memória para refletir a nova ordem (garante serialização correta)
        page.getSections().clear();
        page.getSections().addAll(ordered);
    }
    
    @Transactional
    public void reorderSections(Long salesPageId, ReorderSalesSectionsRequest dto) {
    	SalesPage page = salesPageRepository.findById(salesPageId)
                .orElseThrow(() -> new BusinessException("SalesPage não encontrada"));

        Map<Long, SalesSection> map = page.getSections().stream()
            .collect(Collectors.toMap(SalesSection::getId, Function.identity()));
        
        List<SalesSection> orderedSections = new ArrayList<>();
        
        for (Long id : dto.orderedSectionIds()) {
            SalesSection m = map.get(id);
            if (m == null) throw new BusinessException("Seção " + id + " não pertence à página de vendas");
            orderedSections.add(m);
        }
        for (SalesSection s : page.getSections()) {
            if (!dto.orderedSectionIds().contains(s.getId())) orderedSections.add(s);
        }

        int tmpBase = -1_000_000;
        for (int i = 0; i < orderedSections.size(); i++) {
        	orderedSections.get(i).setPosition(tmpBase - i);
        }
        em.flush();

        for (int i = 0; i < orderedSections.size(); i++) {
        	orderedSections.get(i).setPosition(i + 1);
        }
        em.flush();
    }
}

