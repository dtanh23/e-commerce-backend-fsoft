package com.tanhdev.ecommercebackend.exception;

public class EmptyCartException extends RuntimeException {
    public EmptyCartException(String message) {
        super(message);
    }

    public EmptyCartException(Long cartId) {
        super(String.format("Cart %d is empty. Cannot proceed with checkout.", cartId));
    }
}
