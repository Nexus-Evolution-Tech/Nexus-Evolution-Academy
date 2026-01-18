package com.nexus.evolution.order;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.offer.Offer;
import com.nexus.evolution.offer.OfferRepository;
import com.nexus.evolution.order.dto.CreateOrderRequest;
import com.nexus.evolution.order.dto.OrderResponse;
import com.nexus.evolution.user.UserRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OfferRepository offerRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository,
                        OfferRepository offerRepository,
                        UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.offerRepository = offerRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Long create(CreateOrderRequest dto) {
        Offer offer = offerRepository.findById(dto.offerId())
            .orElseThrow(() -> new RuntimeException("Offer não encontrada"));

        Order order = new Order();
        order.setUser(userRepository.findById(dto.userId()).orElseThrow());
        order.setOffer(offer);
        order.setProduct(offer.getProduct());
        order.setPricingPlan(offer.getPricingPlan());
        order.setStatus(OrderStatus.PENDING);
        order.setCreatedAt(LocalDateTime.now());

        return orderRepository.save(order).getId();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Order não encontrada"));

        return mapToResponse(order);
    }
    
    @Transactional(readOnly = true)
    public List<OrderResponse> findAll(){
    	return orderRepository.findAll().stream().map(this::mapToResponse).toList();
    }

    @Transactional
    public void markAsPaid(Long orderId, String gatewayReferenceId) {
        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setStatus(OrderStatus.PAID);
        order.setGatewayReferenceId(gatewayReferenceId);
    }

    @Transactional
    public void cancel(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setStatus(OrderStatus.CANCELED);
    }
    
    private OrderResponse mapToResponse(Order order) {
    	return new OrderResponse(
                order.getId(),
                order.getStatus(),
                order.getUser().getId(),
                order.getProduct().getId(),
                order.getOffer().getId(),
                order.getPricingPlan().getId(),
                order.getGatewayReferenceId()
            );
    }
}
