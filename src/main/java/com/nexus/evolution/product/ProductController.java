package com.nexus.evolution.product;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nexus.evolution.product.dto.CreateProductRequest;
import com.nexus.evolution.product.dto.ProductResponse;
import com.nexus.evolution.product.dto.UpdateProductRequest;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "Produtos", description = "Endpoint para gerenciar os produtos da plataforma")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }
    
    @GetMapping
    public ResponseEntity<List<ProductResponse>> findAll() {
        return ResponseEntity.ok(productService.findAll());
    }

    @PostMapping
    public ResponseEntity<Long> create(
        @RequestBody CreateProductRequest dto
    ) {
        Long id = productService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(
	    @PathVariable Long id,
	    @RequestBody UpdateProductRequest dto
	) {
	    productService.update(id, dto);
	    return ResponseEntity.noContent().build();
	}
}
