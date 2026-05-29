package com.rabbitmqcart.stock.producer;

import com.rabbitmqcart.stock.config.RabbitMQConfig;
import com.rabbitmqcart.stock.event.StockReservedEvent;
import com.rabbitmqcart.stock.event.StockUnavailableEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class StockProducer {

    private final RabbitTemplate rabbitTemplate;

    public void publishStockReserved(StockReservedEvent event) {
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.STOCK_EXCHANGE,
            RabbitMQConfig.ROUTING_KEY_STOCK_RESERVED,
            event
        );
    }

    public void publishStockUnavailable(StockUnavailableEvent event) {
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.STOCK_EXCHANGE,
            RabbitMQConfig.ROUTING_KEY_STOCK_UNAVAILABLE,
            event
        );
    }
    
}
