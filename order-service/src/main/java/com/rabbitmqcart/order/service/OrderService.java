package com.rabbitmqcart.order.service;

import com.rabbitmqcart.order.dto.request.OrderRequest;
import com.rabbitmqcart.order.dto.response.OrderResponse;
import com.rabbitmqcart.order.enums.OrderStatus;
import com.rabbitmqcart.order.event.OrderCreatedEvent;
import com.rabbitmqcart.order.model.Order;
import com.rabbitmqcart.order.producer.OrderProducer;
import com.rabbitmqcart.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderProducer orderProducer;
    
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Order order = Order.builder()
        .userId(request.getUserId())
        .productId(request.getProductId())
        .quantity(request.getQuantity())
        .status(OrderStatus.PENDING)
        .build();

        Order saved = orderRepository.save(order);

        OrderCreatedEvent event = OrderCreatedEvent.builder()
            .orderId(saved.getId())
            .userId(saved.getUserId())
            .messageId(UUID.randomUUID())
            .productId(saved.getProductId())
            .quantity(saved.getQuantity())
            .build();
        
        orderProducer.publishOrderCreated(event);

        return toResponse(saved);
    }

    public OrderResponse getOrderById(UUID id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
        
        return toResponse(order);
        }
    
    private OrderResponse toResponse(Order order) {
        return OrderResponse.builder()
                .orderId(order.getId())
                .userId(order.getUserId())
                .productId(order.getProductId())
                .quantity(order.getQuantity())
                .totalPrice(order.getTotalPrice())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .build();
    }

}
