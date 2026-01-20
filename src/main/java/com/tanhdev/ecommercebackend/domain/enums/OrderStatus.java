package com.tanhdev.ecommercebackend.domain.enums;

/**
 * Order status lifecycle
 */
public enum OrderStatus {
    PENDING, // Order created, waiting for confirmation
    CONFIRMED, // Order confirmed by admin
    PAID, // Payment received
    PROCESSING, // Being prepared
    SHIPPING, // Out for delivery
    DELIVERED, // Successfully delivered
    CANCELLED // Order cancelled
}
