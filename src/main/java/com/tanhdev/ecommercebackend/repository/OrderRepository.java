package com.tanhdev.ecommercebackend.repository;

import com.tanhdev.ecommercebackend.domain.entity.Order;
import com.tanhdev.ecommercebackend.domain.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

        Optional<Order> findByOrderNumber(String orderNumber);

        Optional<Order> findByTrackingToken(String trackingToken);

        Page<Order> findByOrderStatus(OrderStatus status, Pageable pageable);

        @Query("SELECT o FROM Order o WHERE o.orderStatus = :status AND o.createdAt BETWEEN :fromDate AND :toDate")
        Page<Order> findByOrderStatusAndCreatedAtBetween(
                        @Param("status") OrderStatus status,
                        @Param("fromDate") LocalDateTime fromDate,
                        @Param("toDate") LocalDateTime toDate,
                        Pageable pageable);
}
