package com.nexus.evolution.order;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.offer.Offer;
import com.nexus.evolution.offer.OfferRepository;
import com.nexus.evolution.order.dto.CreateOrderRequest;
import com.nexus.evolution.order.dto.OrderResponse;
import com.nexus.evolution.shared.exception.ResourceNotFoundException;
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
        Offer offer = findOffer(dto.offerId());

        Order order = new Order();
        order.setUser(userRepository.findById(dto.userId()).orElseThrow());
        order.setOffer(offer);
        order.setStatus(OrderStatus.CREATED);
        order.setCreatedAt(Instant.now());

        orderRepository.save(order);

        return order.getId();
    }

    @Transactional(readOnly = true)
    public OrderResponse findById(Long id) {
        Order order = findOrder(id);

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
    public void markAsFailed(Long orderId, String gatewayReferenceId) {
        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setStatus(OrderStatus.FAILED);
    }

    @Transactional
    public void cancel(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setStatus(OrderStatus.CANCELED);
    }
    
    @Transactional
    public void requestRefund(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setStatus(OrderStatus.REFUND_REQUESTED);
    }
    
    @Transactional
    public void confirmRefund(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setStatus(OrderStatus.REFUNDED);
    }
    
    
    private OrderResponse mapToResponse(Order order) {
    	return new OrderResponse(
                order.getId(),
                order.getStatus(),
                order.getUser().getId(),
                order.getOffer().getId(),
                order.getGatewayReferenceId()
            );
    }
    
    private Offer findOffer(Long id) {
    	return offerRepository.findById(id)
        	.orElseThrow(() -> new ResourceNotFoundException("Oferta", id));
    }
    
    private Order findOrder(Long id) {
    	return orderRepository.findById(id)
    		.orElseThrow(() -> new ResourceNotFoundException("Pedido", id));
    }
}
