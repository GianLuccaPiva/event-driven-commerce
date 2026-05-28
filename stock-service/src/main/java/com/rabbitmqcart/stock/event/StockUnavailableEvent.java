package com.rabbitmqcart.stock.event;

import lombok.Builder;
import lombok.Value;
import java.util.UUID;

@Value
@Builder
public class StockUnavailableEvent {
    UUID messageId;
    UUID orderId;
    Long userId;
    
}
