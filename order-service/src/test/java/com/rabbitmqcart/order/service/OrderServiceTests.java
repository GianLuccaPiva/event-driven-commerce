package com.rabbitmqcart.order.service;

import com.rabbitmqcart.order.dto.request.OrderRequest;
import com.rabbitmqcart.order.dto.response.OrderResponse;
import com.rabbitmqcart.order.enums.OrderStatus;
import com.rabbitmqcart.order.event.OrderCreatedEvent;
import com.rabbitmqcart.order.model.Order;
import com.rabbitmqcart.order.producer.OrderProducer;
import com.rabbitmqcart.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTests {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderProducer orderProducer;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createdOrder_shouldSavenAndPublishEvent_whenRequestIsValid() {

        OrderRequest request = OrderRequest.builder()
                .userId(1L)
                .productId(10L)
                .quantity(2)
                .build();
        
        Order savedOrder = Order.builder()
                    .id(UUID.randomUUID())
                    .userId(1L)
                    .productId(10L)
                    .quantity(2)
                    .status(OrderStatus.PENDING)
                    .build();

        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        OrderResponse response = orderService.createOrder(request);

        assertThat(response.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getProductId()).isEqualTo(10L);
        assertThat(response.getQuantity()).isEqualTo(2);
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(orderProducer, times(1)).publishOrderCreated(any(OrderCreatedEvent.class));
    }

    @Test
    void createOrder_shouldNotPublishEvent_whenRepositoryFails() {

        OrderRequest request = OrderRequest.builder()
                .userId(1L)
                .productId(10L)
                .quantity(2)
                .build();
        
        when(orderRepository.save(any(Order.class)))
            .thenThrow(new RuntimeException("Database unvailable"));
        
        assertThrows(RuntimeException.class, () -> orderService.createOrder(request));
        verify(orderProducer, never()).publishOrderCreated(any(OrderCreatedEvent.class));
    }

    @Test
    void getOrderById_shouldReturnResponse_whenOrderExists() {
        
        UUID orderId = UUID.randomUUID();

        Order order = Order.builder()
                .id(orderId)
                .userId(1L)
                .productId(10L)
                .quantity(2)
                .status(OrderStatus.PENDING)
                .build();
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(order));

        OrderResponse response = orderService.getOrderById(orderId);

        assertThat(response.getOrderId()).isEqualTo(orderId);
        assertThat(response.getStatus()).isEqualTo(OrderStatus.PENDING);
        assertThat(response.getUserId()).isEqualTo(1L);
    }

    @Test
    void getOrderById_shouldThrowException_whenOrderNotFound() {
    
    UUID orderId = UUID.randomUUID();

    when(orderRepository.findById(orderId)).thenReturn(Optional.empty());

    RuntimeException exception = assertThrows(
            RuntimeException.class,
            () -> orderService.getOrderById(orderId)
    );

    assertThat(exception.getMessage()).contains("Order not found");
}
    
}
