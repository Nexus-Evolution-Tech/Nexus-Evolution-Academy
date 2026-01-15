package com.nexus.evolution.salespage;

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
    public Long create(@RequestBody CreateSalesPageRequest dto) {
        return salesPageService.create(dto);
    }

    @GetMapping("/{slug}")
    public SalesPageResponse getBySlug(@PathVariable String slug) {
        return salesPageService.findBySlug(slug);
    }
}
