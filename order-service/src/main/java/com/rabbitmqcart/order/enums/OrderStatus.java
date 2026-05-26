package com.rabbitmqcart.order.enums;

public enum OrderStatus {
    PENDING,
    STOCK_OK,
    CONFIRMED,
    CANCELLED_OUT_OF_STOCK,
    CANCELLED_PAYMENT_FAILED
}
