package com.rabbitmqcart.stock.event;

import lombok.Builder;
import lombok.Value;
import java.math.BigDecimal;
import java.util.UUID;

@Value
@Builder
public class StockReservedEvent {
    UUID messageId;
    UUID orderId;
    Long userId;
    BigDecimal totalPrice;
    
}
