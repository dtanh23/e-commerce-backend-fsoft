package com.tanhdev.ecommercebackend.exception;

public class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String identifier, String value) {
        super(String.format("Order not found with %s: '%s'", identifier, value));
    }
}
