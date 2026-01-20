package com.tanhdev.ecommercebackend.domain.enums;

/**
 * Stock reservation status
 */
public enum ReservationStatus {
    ACTIVE, // Currently reserving stock
    CONFIRMED, // Converted to order
    EXPIRED, // Reservation timeout, stock returned
    CANCELLED // Customer cancelled
}
