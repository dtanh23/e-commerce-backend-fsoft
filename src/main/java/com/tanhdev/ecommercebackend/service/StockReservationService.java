package com.tanhdev.ecommercebackend.service;

import com.tanhdev.ecommercebackend.domain.entity.Cart;
import com.tanhdev.ecommercebackend.domain.entity.CartItem;
import com.tanhdev.ecommercebackend.domain.entity.ProductVariant;
import com.tanhdev.ecommercebackend.domain.entity.StockReservation;
import com.tanhdev.ecommercebackend.domain.enums.ReservationStatus;
import com.tanhdev.ecommercebackend.dto.response.ReservationDTO;
import com.tanhdev.ecommercebackend.exception.InsufficientStockException;
import com.tanhdev.ecommercebackend.exception.ReservationException;
import com.tanhdev.ecommercebackend.exception.ResourceNotFoundException;
import com.tanhdev.ecommercebackend.repository.CartRepository;
import com.tanhdev.ecommercebackend.repository.ProductVariantRepository;
import com.tanhdev.ecommercebackend.repository.StockReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class StockReservationService {

    private final ProductVariantRepository variantRepository;
    private final StockReservationRepository reservationRepository;
    private final CartRepository cartRepository;

    @Value("${app.reservation.timeout-minutes:15}")
    private int reservationTimeoutMinutes;

    /**
     * Reserve stock for a single variant with pessimistic locking
     * This prevents race conditions when multiple users try to buy the last item
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ReservationDTO reserveStock(Long cartId, Long variantId, Integer quantity) {
        log.info("Reserving {} units of variant {} for cart {}", quantity, variantId, cartId);

        // Acquire pessimistic write lock on variant row
        ProductVariant variant = variantRepository.findByIdWithLock(variantId)
                .orElseThrow(() -> new ResourceNotFoundException("ProductVariant", "id", variantId));

        // Check if sufficient stock available
        if (variant.getStockQuantity() < quantity) {
            throw new InsufficientStockException(
                    variantId,
                    quantity,
                    variant.getStockQuantity());
        }

        // Deduct stock from variant
        variant.setStockQuantity(variant.getStockQuantity() - quantity);
        variantRepository.save(variant);

        // Create reservation record
        LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(reservationTimeoutMinutes);

        StockReservation reservation = StockReservation.builder()
                .variantId(variantId)
                .cartId(cartId)
                .quantity(quantity)
                .status(ReservationStatus.ACTIVE)
                .expiresAt(expiresAt)
                .build();

        reservation = reservationRepository.save(reservation);

        log.info("Reserved {} units of variant {}. New stock: {}. Expires at: {}",
                quantity, variantId, variant.getStockQuantity(), expiresAt);

        return toReservationDTO(reservation, variant);
    }

    /**
     * Reserve all items in a cart atomically
     * If any item fails, entire transaction rolls back
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public List<ReservationDTO> reserveCartItems(Long cartId) {
        log.info("Reserving all items in cart {}", cartId);

        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "id", cartId));

        if (cart.getItems().isEmpty()) {
            throw new ReservationException("Cannot reserve empty cart");
        }

        List<ReservationDTO> reservations = new ArrayList<>();

        for (CartItem item : cart.getItems()) {
            ReservationDTO reservation = reserveStock(
                    cartId,
                    item.getVariant().getId(),
                    item.getQuantity());
            reservations.add(reservation);
        }

        log.info("Successfully reserved {} items for cart {}", reservations.size(), cartId);
        return reservations;
    }

    /**
     * Confirm reservation when order is placed successfully
     * Stock remains deducted, status changes to CONFIRMED
     */
    @Transactional
    public void confirmReservation(Long reservationId) {
        StockReservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("StockReservation", "id", reservationId));

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new ReservationException(
                    "Cannot confirm reservation with status: " + reservation.getStatus());
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);
        reservationRepository.save(reservation);

        log.info("Confirmed reservation {} for variant {}", reservationId, reservation.getVariantId());
    }

    /**
     * Confirm all reservations for a cart
     */
    @Transactional
    public void confirmCartReservations(Long cartId) {
        List<StockReservation> reservations = reservationRepository.findByCartIdAndStatus(
                cartId,
                ReservationStatus.ACTIVE);

        for (StockReservation reservation : reservations) {
            reservation.setStatus(ReservationStatus.CONFIRMED);
            reservationRepository.save(reservation);
        }

        log.info("Confirmed {} reservations for cart {}", reservations.size(), cartId);
    }

    /**
     * Release/Cancel reservation and restore stock
     * Used when user cancels checkout or reservation expires
     */
    @Transactional
    public void releaseReservation(Long reservationId) {
        StockReservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("StockReservation", "id", reservationId));

        if (reservation.getStatus() != ReservationStatus.ACTIVE) {
            throw new ReservationException(
                    "Cannot release reservation with status: " + reservation.getStatus());
        }

        // Restore stock to variant
        ProductVariant variant = variantRepository.findByIdWithLock(reservation.getVariantId())
                .orElseThrow(() -> new ResourceNotFoundException("ProductVariant", "id", reservation.getVariantId()));

        variant.setStockQuantity(variant.getStockQuantity() + reservation.getQuantity());
        variantRepository.save(variant);

        // Mark reservation as cancelled
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);

        log.info("Released reservation {} for variant {}. Restored {} units. New stock: {}",
                reservationId, variant.getId(), reservation.getQuantity(), variant.getStockQuantity());
    }

    /**
     * Release all active reservations for a cart
     */
    @Transactional
    public void releaseCartReservations(Long cartId) {
        List<StockReservation> reservations = reservationRepository.findByCartIdAndStatus(
                cartId,
                ReservationStatus.ACTIVE);

        for (StockReservation reservation : reservations) {
            releaseReservation(reservation.getId());
        }

        log.info("Released {} reservations for cart {}", reservations.size(), cartId);
    }

    /**
     * Background job to cleanup expired reservations
     * Runs every minute to find and release expired reservations
     */
    @Scheduled(fixedRate = 60000) // Every 60 seconds
    @Transactional
    public void cleanupExpiredReservations() {
        LocalDateTime now = LocalDateTime.now();

        List<StockReservation> expiredReservations = reservationRepository.findExpiredReservations(
                now,
                ReservationStatus.ACTIVE);

        if (expiredReservations.isEmpty()) {
            return;
        }

        log.info("Found {} expired reservations to cleanup", expiredReservations.size());

        for (StockReservation reservation : expiredReservations) {
            try {
                // Restore stock
                ProductVariant variant = variantRepository.findByIdWithLock(reservation.getVariantId())
                        .orElseThrow(() -> new ResourceNotFoundException("ProductVariant", "id",
                                reservation.getVariantId()));

                variant.setStockQuantity(variant.getStockQuantity() + reservation.getQuantity());
                variantRepository.save(variant);

                // Mark as expired
                reservation.setStatus(ReservationStatus.EXPIRED);
                reservationRepository.save(reservation);

                log.info("Expired reservation {} for variant {}. Restored {} units",
                        reservation.getId(), variant.getId(), reservation.getQuantity());

            } catch (Exception e) {
                log.error("Error cleaning up reservation {}: {}", reservation.getId(), e.getMessage());
            }
        }

        log.info("Cleanup completed. Processed {} expired reservations", expiredReservations.size());
    }

    private ReservationDTO toReservationDTO(StockReservation reservation, ProductVariant variant) {
        return ReservationDTO.builder()
                .id(reservation.getId())
                .variantId(variant.getId())
                .variantSku(variant.getSku())
                .productName(variant.getProduct().getName())
                .quantity(reservation.getQuantity())
                .status(reservation.getStatus())
                .expiresAt(reservation.getExpiresAt())
                .createdAt(reservation.getCreatedAt())
                .build();
    }
}
