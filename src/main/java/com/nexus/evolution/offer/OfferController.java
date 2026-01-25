package com.nexus.evolution.offer;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.nexus.evolution.course.CourseCategory;
import com.nexus.evolution.offer.dto.CreateOfferRequest;
import com.nexus.evolution.offer.dto.OfferResponse;
import com.nexus.evolution.offer.dto.UpdateOfferRequest;

import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("api/v1/offers")
@Tag(name = "Ofertas", description = "Endpoint para gerenciamento das ofertas dos produtos")
public class OfferController {

    private final OfferService offerService;

    public OfferController(OfferService offerService) {
        this.offerService = offerService;
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Long> create(@RequestBody CreateOfferRequest dto) {
    	Long id = offerService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }
    
    @PutMapping("/{id}/status/{status}")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> update(
    	@PathVariable Long id,
    	@Parameter(description = "Status da Oferta", schema = @Schema(implementation = OfferStatus.class))
        @PathVariable("status") OfferStatus status,
    	@RequestBody UpdateOfferRequest dto
    ) {
        offerService.update(id, dto, status);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OfferResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(offerService.findById(id));
    }
    
    @GetMapping
    public ResponseEntity<List<OfferResponse>> getAll() {
    	return ResponseEntity.ok(offerService.findAll());
    }
}
