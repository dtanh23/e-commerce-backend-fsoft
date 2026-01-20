package com.tanhdev.ecommercebackend.domain.enums;

/**
 * Payment status
 */
public enum PaymentStatus {
    PENDING, // Waiting for payment
    PAID, // Payment received
    FAILED, // Payment failed
    REFUNDED // Payment refunded
}
