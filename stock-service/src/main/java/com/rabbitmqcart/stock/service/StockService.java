package com.rabbitmqcart.stock.service;

import com.rabbitmqcart.stock.event.OrderCreatedEvent;
import com.rabbitmqcart.stock.event.StockReservedEvent;
import com.rabbitmqcart.stock.event.StockUnavailableEvent;
import com.rabbitmqcart.stock.model.Product;
import com.rabbitmqcart.stock.producer.StockProducer;
import com.rabbitmqcart.stock.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StockService {

    private final ProductRepository productRepository;
    private final StockProducer stockProducer;

    @Transactional
    public void processOrder(OrderCreatedEvent event) {
        Optional<Product> optionalProduct = productRepository.findById(event.getProductId());

        if (optionalProduct.isEmpty() || optionalProduct.get().getQuantity() < event.getQuantity()) {
            stockProducer.publishStockUnavailable(
                StockUnavailableEvent.builder()
                .messageId(UUID.randomUUID())
                .orderId(event.getOrderId())
                .userId(event.getUserId())
                .build()
            );
            return;
        }

        Product product = optionalProduct.get();
        product.setQuantity(product.getQuantity() - event.getQuantity());
        productRepository.save(product);

        BigDecimal totalPrice = product.getUnitPrice()
                    .multiply(BigDecimal.valueOf(event.getQuantity()));
        
        stockProducer.publishStockReserved(
            StockReservedEvent.builder()
                    .messageId(UUID.randomUUID())
                    .orderId(event.getOrderId())
                    .userId(event.getUserId())
                    .totalPrice(totalPrice)
                    .build()  
        );
    }
    
}
