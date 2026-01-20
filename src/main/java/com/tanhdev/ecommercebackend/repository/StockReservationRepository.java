package com.tanhdev.ecommercebackend.repository;

import com.tanhdev.ecommercebackend.domain.entity.StockReservation;
import com.tanhdev.ecommercebackend.domain.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StockReservationRepository extends JpaRepository<StockReservation, Long> {

    List<StockReservation> findByCartId(Long cartId);

    List<StockReservation> findByCartIdAndStatus(Long cartId, ReservationStatus status);

    /**
     * Find expired reservations for cleanup job
     */
    @Query("SELECT sr FROM StockReservation sr WHERE sr.expiresAt < :now AND sr.status = :status")
    List<StockReservation> findExpiredReservations(
            @Param("now") LocalDateTime now,
            @Param("status") ReservationStatus status);

    /**
     * Find active reservations by variant
     */
    List<StockReservation> findByVariantIdAndStatus(Long variantId, ReservationStatus status);
}
