package com.rabbitmqcart.order.dto.response;

import com.rabbitmqcart.order.enums.OrderStatus;
import lombok.Builder;
import lombok.Value;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;


@Value
@Builder
public class OrderResponse {
    UUID orderId;
    Long userId;
    Long productId;
    Integer quantity;
    BigDecimal totalPrice;
    OrderStatus status;
    LocalDateTime createdAt;
    LocalDateTime updatedAt;
    
}
