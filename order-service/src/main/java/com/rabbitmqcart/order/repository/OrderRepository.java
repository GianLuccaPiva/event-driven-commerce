package com.rabbitmqcart.order.repository;

import com.rabbitmqcart.order.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface OrderRepository extends JpaRepository<Order, UUID>{
    
}
