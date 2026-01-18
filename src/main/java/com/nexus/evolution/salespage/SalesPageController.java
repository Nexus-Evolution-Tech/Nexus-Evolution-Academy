package com.nexus.evolution.salespage;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nexus.evolution.salespage.dto.CreateSalesPageRequest;
import com.nexus.evolution.salespage.dto.SalesPageResponse;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/sales-pages")
@Tag(name = "Páginas de Vendas", description = "Endpoint para gerenciar as páginas de vendas dos produtos")
public class SalesPageController {

    private final SalesPageService salesPageService;

    public SalesPageController(SalesPageService salesPageService) {
        this.salesPageService = salesPageService;
    }

    @PostMapping
    public ResponseEntity<Long> create(@RequestBody CreateSalesPageRequest dto) {
        Long id = salesPageService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }

    @GetMapping("/{slug}")
    public ResponseEntity<SalesPageResponse> getBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(salesPageService.findBySlug(slug));
    }
}
