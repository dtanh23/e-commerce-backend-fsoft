package com.tanhdev.ecommercebackend.service;

import com.tanhdev.ecommercebackend.domain.entity.Order;
import com.tanhdev.ecommercebackend.domain.entity.OrderStatusHistory;
import com.tanhdev.ecommercebackend.domain.enums.OrderStatus;
import com.tanhdev.ecommercebackend.dto.response.OrderDTO;
import com.tanhdev.ecommercebackend.dto.response.OrderTrackingDTO;
import com.tanhdev.ecommercebackend.exception.OrderNotFoundException;
import com.tanhdev.ecommercebackend.mapper.OrderMapper;
import com.tanhdev.ecommercebackend.repository.OrderRepository;
import com.tanhdev.ecommercebackend.repository.OrderStatusHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderStatusHistoryRepository statusHistoryRepository;
    private final OrderMapper orderMapper;
    private final EmailService emailService;

    /**
     * Get order by order number
     */
    @Transactional(readOnly = true)
    public OrderDTO getOrderByNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("orderNumber", orderNumber));

        return orderMapper.toOrderDTO(order);
    }

    /**
     * Track order by tracking token (Public API - no auth)
     */
    @Transactional(readOnly = true)
    public OrderTrackingDTO trackOrder(String trackingToken) {
        Order order = orderRepository.findByTrackingToken(trackingToken)
                .orElseThrow(() -> new OrderNotFoundException("trackingToken", trackingToken));

        return orderMapper.toOrderTrackingDTO(order);
    }

    /**
     * Get all orders with filtering (Admin)
     */
    @Transactional(readOnly = true)
    public Page<OrderDTO> getAllOrders(OrderStatus status, LocalDateTime fromDate,
            LocalDateTime toDate, int page, int size) {

        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());

        Page<Order> orders;

        if (status != null && fromDate != null && toDate != null) {
            orders = orderRepository.findByOrderStatusAndCreatedAtBetween(
                    status, fromDate, toDate, pageable);
        } else if (status != null) {
            orders = orderRepository.findByOrderStatus(status, pageable);
        } else {
            orders = orderRepository.findAll(pageable);
        }

        return orders.map(orderMapper::toOrderDTO);
    }

    /**
     * Update order status (Admin) with state transition validation
     */
    @Transactional
    public OrderDTO updateOrderStatus(String orderNumber, OrderStatus newStatus, String notes) {
        log.info("Updating order {} status to {}", orderNumber, newStatus);

        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("orderNumber", orderNumber));

        OrderStatus oldStatus = order.getOrderStatus();

        // Validate state transition
        validateStatusTransition(oldStatus, newStatus);

        // Update order status
        order.setOrderStatus(newStatus);
        orderRepository.save(order);

        // Create status history
        OrderStatusHistory statusHistory = OrderStatusHistory.builder()
                .order(order)
                .fromStatus(oldStatus.name())
                .toStatus(newStatus.name())
                .note(notes != null ? notes : "Status updated by admin")
                .build();
        statusHistoryRepository.save(statusHistory);

        // Send status update email
        String emailMessage = buildStatusUpdateMessage(oldStatus, newStatus);
        emailService.sendOrderStatusUpdate(order, emailMessage);

        log.info("Order {} status updated: {} → {}", orderNumber, oldStatus, newStatus);

        return orderMapper.toOrderDTO(order);
    }

    /**
     * Validate if status transition is allowed
     * Valid transitions:
     * PENDING → CONFIRMED, CANCELLED
     * CONFIRMED → PROCESSING, CANCELLED
     * PROCESSING → SHIPPING, CANCELLED
     * SHIPPING → DELIVERED, CANCELLED
     * DELIVERED → (terminal state, no transitions allowed)
     * CANCELLED → (terminal state, no transitions allowed)
     */
    private void validateStatusTransition(OrderStatus from, OrderStatus to) {
        if (from == to) {
            return; // Same status, no validation needed
        }

        boolean isValid = switch (from) {
            case PENDING -> to == OrderStatus.CONFIRMED || to == OrderStatus.CANCELLED;
            case CONFIRMED -> to == OrderStatus.PROCESSING || to == OrderStatus.CANCELLED;
            case PROCESSING -> to == OrderStatus.SHIPPING || to == OrderStatus.CANCELLED;
            case SHIPPING -> to == OrderStatus.DELIVERED || to == OrderStatus.CANCELLED;
            case DELIVERED, CANCELLED -> false; // Terminal states
            default -> false;
        };

        if (!isValid) {
            throw new IllegalStateException(
                    String.format("Invalid status transition: %s → %s. Order in %s state cannot be changed to %s.",
                            from, to, from, to));
        }
    }

    private String buildStatusUpdateMessage(OrderStatus oldStatus, OrderStatus newStatus) {
        return switch (newStatus) {
            case CONFIRMED -> "Your payment has been confirmed. We're preparing your order.";
            case PROCESSING -> "Your order is being processed.";
            case DELIVERED -> "Your order has been delivered. Thank you for shopping with us!";
            case CANCELLED -> "Your order has been cancelled.";
            default -> "Your order status has been updated to: " + newStatus;
        };
    }
}
