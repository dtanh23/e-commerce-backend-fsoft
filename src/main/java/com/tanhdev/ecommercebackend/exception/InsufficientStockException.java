package com.tanhdev.ecommercebackend.exception;

public class InsufficientStockException extends RuntimeException {
    public InsufficientStockException(String message) {
        super(message);
    }

    public InsufficientStockException(Long variantId, int requested, int available) {
        super(String.format("Insufficient stock for variant ID %d. Requested: %d, Available: %d",
                variantId, requested, available));
    }
}
