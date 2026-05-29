package com.rabbitmqcart.stock.consumer;

import com.rabbitmqcart.stock.config.RabbitMQConfig;
import com.rabbitmqcart.stock.event.OrderCreatedEvent;
import com.rabbitmqcart.stock.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class StockConsumer {

    private final StockService stockService;

    @RabbitListener(queues = RabbitMQConfig.STOCK_QUEUE)
    public void consume(OrderCreatedEvent event) {
        stockService.processOrder(event);
    }
    
}
