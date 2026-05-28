package com.rabbitmqcart.stock.repository;

import com.rabbitmqcart.stock.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    
}
