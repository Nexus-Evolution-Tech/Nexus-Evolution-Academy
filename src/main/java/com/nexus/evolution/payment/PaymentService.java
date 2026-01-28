package com.nexus.evolution.payment;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.nexus.evolution.order.Order;
import com.nexus.evolution.order.OrderRepository;
import com.nexus.evolution.order.OrderStatus;
import com.nexus.evolution.payment.dto.CreatePaymentRequest;
import com.nexus.evolution.payment.dto.CreatePaymentResponse;
import com.nexus.evolution.shared.exception.ResourceNotFoundException;
import com.stripe.Stripe;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentCreateParams;

import jakarta.annotation.PostConstruct;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @Value("${stripe.secret-key}")
    private String stripeSecretKey;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository
    ) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    @PostConstruct
    void initStripe() {
        Stripe.apiKey = stripeSecretKey;
    }

    /* ================= USER FLOW ================= */

    @Transactional
    public CreatePaymentResponse createPayment(CreatePaymentRequest dto) {

        Order order = orderRepository.findById(dto.orderId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pedido", dto.orderId())
                );

        if (order.getStatus() == OrderStatus.PAID) {
            throw new IllegalStateException("Pedido já pago");
        }

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setMethod(dto.method());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setPaidAt(LocalDateTime.now());

        payment = paymentRepository.save(payment);

        PaymentIntentCreateParams.Builder builder =
                PaymentIntentCreateParams.builder()
                        .setAmount(dto.amount())
                        .setCurrency("brl")
                        .putMetadata("paymentId", payment.getId().toString())
                        .putMetadata("orderId", order.getId().toString());

        // Método de pagamento
        if (dto.method() == PaymentMethod.PIX) {
            builder.addPaymentMethodType("pix");
        } else {
            builder.setAutomaticPaymentMethods(
                    PaymentIntentCreateParams
                            .AutomaticPaymentMethods
                            .builder()
                            .setEnabled(true)
                            .build()
            );
        }

        PaymentIntent intent;
        try {
            intent = PaymentIntent.create(builder.build());
        } catch (Exception e) {
            throw new RuntimeException("Erro ao criar PaymentIntent" + e.getMessage());
        }

        payment.setGatewayReferenceId(intent.getId());

        return new CreatePaymentResponse(
                payment.getId(),
                intent.getClientSecret()
        );
    }

    /* ================= STRIPE FLOW ================= */

    @Transactional
    public void handlePaymentSucceeded(PaymentIntent intent, String rawPayload) {

        Payment payment = findPayment(intent);

        if (payment.getStatus() == PaymentStatus.PAID) return;

        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidAt(LocalDateTime.now());
        payment.setRawPayload(rawPayload);

        payment.getOrder().setStatus(OrderStatus.PAID);
    }

    @Transactional
    public void handlePaymentFailed(PaymentIntent intent, String rawPayload) {

        Payment payment = findPayment(intent);

        if (payment.getStatus() == PaymentStatus.FAILED) return;

        payment.setStatus(PaymentStatus.FAILED);
        payment.setRawPayload(rawPayload);
    }

    @Transactional
    public void handlePaymentCanceled(PaymentIntent intent, String rawPayload) {

        Payment payment = findPayment(intent);

        if (payment.getStatus() == PaymentStatus.CANCELED) return;

        payment.setStatus(PaymentStatus.CANCELED);
        payment.setRawPayload(rawPayload);
    }

    private Payment findPayment(PaymentIntent intent) {

        String paymentId = intent.getMetadata().get("paymentId");

        if (paymentId == null) {
            throw new IllegalStateException("PaymentIntent sem paymentId");
        }

        return paymentRepository.findById(Long.valueOf(paymentId))
                .orElseThrow(() ->
                        new ResourceNotFoundException("Pagamento", paymentId)
                );
    }
}
