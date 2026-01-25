package com.nexus.evolution.order;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.nexus.evolution.order.dto.CreateOrderRequest;
import com.nexus.evolution.order.dto.OrderResponse;

import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("api/v1/orders")
@Tag(name = "Pedidos", description = "Endpoint para gerenciamento de pedidos")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Long> create(@RequestBody CreateOrderRequest dto) {
        Long id = service.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(id);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }
    
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getAll(){
    	return ResponseEntity.ok(service.findAll());
    }
    
    @PatchMapping("/{id}/paid")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> markAsPaid(
            @PathVariable Long id,
            @RequestParam String gatewayReferenceId
    ) {
        service.markAsPaid(id, gatewayReferenceId);
        return ResponseEntity.noContent().build();
    }
    
    @PatchMapping("/{id}/failed")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> markAsFailed(
            @PathVariable Long id,
            @RequestParam String gatewayReferenceId
    ) {
        service.markAsFailed(id, gatewayReferenceId);
        return ResponseEntity.noContent().build();
    }
    
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        service.cancel(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/refund/request")
    public ResponseEntity<Void> requestRefund(@PathVariable Long id) {
        service.requestRefund(id);
        return ResponseEntity.noContent().build();
    }
    
    @PatchMapping("/{id}/refund/confirm")
    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    public ResponseEntity<Void> confirmRefund(@PathVariable Long id) {
        service.confirmRefund(id);
        return ResponseEntity.noContent().build();
    }
}
