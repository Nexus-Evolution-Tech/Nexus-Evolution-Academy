package com.nexus.evolution.salespage;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nexus.evolution.course.CourseCategory;
import com.nexus.evolution.salespage.aggregate.SalesSectionType;
import com.nexus.evolution.salespage.dto.CreateSalesPageRequest;
import com.nexus.evolution.salespage.dto.CreateSalesSectionRequest;
import com.nexus.evolution.salespage.dto.ReorderSalesSectionsRequest;
import com.nexus.evolution.salespage.dto.SalesPageResponse;
import com.nexus.evolution.salespage.dto.UpdateSalesSectionRequest;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/sales-pages")
@Tag(name = "Páginas de Vendas", description = "Endpoint para gerenciar as páginas de vendas dos produtos")
public class SalesPageController {

    private final SalesPageService salesPageService;

    public SalesPageController(SalesPageService salesPageService) {
        this.salesPageService = salesPageService;
    }
    
    @PostMapping("/status/{status}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Long> create(
    	@RequestBody CreateSalesPageRequest dto
    ) {
        Long id = salesPageService.create(dto);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }
    
    @PatchMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> publish(@PathVariable Long id) {
        salesPageService.publish(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/archive")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> archive(@PathVariable Long id) {
        salesPageService.archive(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{pageId}/sections/type/{type}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> addSection(
            @PathVariable Long pageId,
            @Parameter(description = "Tipo da Seção", schema = @Schema(implementation = SalesSectionType.class))
            @PathVariable("type") SalesSectionType type,
            @RequestBody CreateSalesSectionRequest dto
    ) {
        salesPageService.addSection(pageId, dto, type);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    
    @PatchMapping("{pageId}/section/{sectionId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> updateSection(
            @PathVariable Long pageId,
            @PathVariable Long sectionId,
            @RequestBody UpdateSalesSectionRequest dto
    ) {
        salesPageService.updateSection(pageId, sectionId, dto);
        return ResponseEntity.noContent().build();
    }
    
    @DeleteMapping("/{pageId}/{sectionId}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> deleteSection(
            @PathVariable Long pageId,
            @PathVariable Long sectionId
    ) {
        salesPageService.deleteSection(pageId, sectionId);
        return ResponseEntity.noContent().build();
    }
    
    @PatchMapping("/{pageId}/reorder")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> reorder(
            @PathVariable Long pageId,
            @RequestBody ReorderSalesSectionsRequest dto
    ) {
        salesPageService.reorderSections(pageId, dto);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<SalesPageResponse>> findAll() {
        return ResponseEntity.ok(salesPageService.findAll());
    }

    @GetMapping("/id/{id}")
    public ResponseEntity<SalesPageResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(salesPageService.findById(id));
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<SalesPageResponse> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(salesPageService.findBySlug(slug));
    }
}
