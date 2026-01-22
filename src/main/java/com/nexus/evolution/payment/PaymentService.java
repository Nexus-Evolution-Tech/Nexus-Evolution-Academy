package com.nexus.evolution.payment;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.order.Order;
import com.nexus.evolution.order.OrderRepository;
import com.nexus.evolution.order.OrderStatus;
import com.nexus.evolution.payment.dto.CreatePaymentRequest;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          OrderRepository orderRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Long create(CreatePaymentRequest dto, PaymentMethod method, String rawPayload) {
        Order order = orderRepository.findById(dto.orderId())
            .orElseThrow(() -> new RuntimeException("Order não encontrada"));

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setMethod(method);
        payment.setStatus(PaymentStatus.PENDING);
        payment.setRawPayload(rawPayload);

        return paymentRepository.save(payment).getId();
    }

    @Transactional
    public void markAsPaid(Long paymentId, String gatewayReferenceId) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow();

        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(LocalDateTime.now());

        // Atualiza o status do Order também
        Order order = payment.getOrder();
        order.setStatus(OrderStatus.PAID);
        order.setGatewayReferenceId(gatewayReferenceId);
    }

    @Transactional
    public void markAsFailed(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow();

        payment.setStatus(PaymentStatus.FAILED);
    }
}
