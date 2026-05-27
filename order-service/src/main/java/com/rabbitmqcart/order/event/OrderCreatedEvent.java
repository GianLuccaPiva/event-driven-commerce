package com.rabbitmqcart.order.event;

import lombok.Builder;
import lombok.Value;
import java.util.UUID;


@Value
@Builder
public class OrderCreatedEvent {
    UUID orderId;
    Long userId;
    UUID messageId;
    Long productId;
    Integer quantity;
    
}
