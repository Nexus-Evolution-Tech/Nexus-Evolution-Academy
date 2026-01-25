package com.nexus.evolution.product;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.nexus.evolution.course.CourseStatus;
import com.nexus.evolution.product.dto.CreateProductRequest;
import com.nexus.evolution.product.dto.ProductResponse;
import com.nexus.evolution.product.dto.UpdateProductRequest;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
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

    @PostMapping("/type/{type}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Long> create(
		@Parameter(description = "Tipo do produto", schema = @Schema(implementation = ProductType.class))
        @PathVariable("type") ProductType type,
        @RequestBody CreateProductRequest dto
    ) {
        Long id = productService.create(dto, type);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }
    
    @PatchMapping("/{id}/type/{type}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> update(
	    @PathVariable Long id,
	    @Parameter(description = "Tipo do produto", schema = @Schema(implementation = ProductType.class))
        @PathVariable("type") ProductType type,
	    @RequestBody UpdateProductRequest dto
	) {
	    productService.update(id, dto, type);
	    return ResponseEntity.noContent().build();
	}
}
