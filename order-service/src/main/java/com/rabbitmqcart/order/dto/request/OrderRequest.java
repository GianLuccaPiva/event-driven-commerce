package com.rabbitmqcart.order.dto.request;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Builder;
import lombok.Value;


@Value
@Builder
public class OrderRequest {
   @NotNull @Positive Long userId;
   @NotNull @Positive Long productId;
   @NotNull @Positive Integer quantity;
    
}
