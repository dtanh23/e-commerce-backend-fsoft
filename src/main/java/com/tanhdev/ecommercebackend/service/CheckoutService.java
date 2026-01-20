package com.tanhdev.ecommercebackend.service;

import com.tanhdev.ecommercebackend.domain.entity.*;
import com.tanhdev.ecommercebackend.domain.enums.OrderStatus;
import com.tanhdev.ecommercebackend.dto.request.CheckoutRequest;
import com.tanhdev.ecommercebackend.dto.response.OrderDTO;
import com.tanhdev.ecommercebackend.dto.response.ReservationDTO;
import com.tanhdev.ecommercebackend.exception.EmptyCartException;
import com.tanhdev.ecommercebackend.exception.OrderNotFoundException;
import com.tanhdev.ecommercebackend.exception.ResourceNotFoundException;
import com.tanhdev.ecommercebackend.mapper.OrderMapper;
import com.tanhdev.ecommercebackend.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CheckoutService {

        private final CartRepository cartRepository;
        private final CartItemRepository cartItemRepository;
        private final OrderRepository orderRepository;
        private final OrderItemRepository orderItemRepository;
        private final OrderStatusHistoryRepository statusHistoryRepository;
        private final StockReservationService stockReservationService;
        private final EmailService emailService;
        private final OrderMapper orderMapper;

        private final Random random = new Random();

        /**
         * Process checkout: Reserve stock, create order, clear cart, send email
         * All operations in one transaction - if any fails, all rollback
         */
        @Transactional
        public OrderDTO checkout(String sessionId, CheckoutRequest request) {
                log.info("Processing checkout for session: {}", sessionId);

                // 1. Find cart
                Cart cart = cartRepository.findBySessionId(sessionId)
                                .orElseThrow(() -> new ResourceNotFoundException("Cart", "sessionId", sessionId));

                // 2. Validate cart not empty
                if (cart.getItems().isEmpty()) {
                        throw new EmptyCartException(cart.getId());
                }

                // 3. Reserve stock for all cart items (will throw exception if insufficient)
                List<ReservationDTO> reservations = stockReservationService.reserveCartItems(cart.getId());
                log.info("Reserved stock for {} items", reservations.size());

                // 4. Calculate total amount
                BigDecimal totalAmount = cart.getItems().stream()
                                .map(item -> item.getVariant().getPrice()
                                                .multiply(BigDecimal.valueOf(item.getQuantity())))
                                .reduce(BigDecimal.ZERO, BigDecimal::add);

                // 5. Create Order entity
                Order order = Order.builder()
                                .orderNumber(generateOrderNumber())
                                .trackingToken(UUID.randomUUID().toString())
                                .orderStatus(OrderStatus.PENDING)
                                .customerName(request.getCustomerName())
                                .customerEmail(request.getCustomerEmail())
                                .customerPhone(request.getCustomerPhone())
                                .shippingAddress(request.getShippingAddress())
                                .paymentMethod(request.getPaymentMethod())
                                .subtotal(totalAmount)
                                .totalAmount(totalAmount)
                                .build();

                order = orderRepository.save(order);
                log.info("Created order: {}", order.getOrderNumber());

                // 6. Create OrderItem entities (snapshot cart items)
                List<OrderItem> orderItems = new ArrayList<>();
                for (CartItem cartItem : cart.getItems()) {
                        ProductVariant variant = cartItem.getVariant();
                        Product product = variant.getProduct();

                        BigDecimal subtotal = variant.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));

                        // Build variant info string
                        StringBuilder variantInfo = new StringBuilder();
                        if (variant.getSize() != null) {
                                variantInfo.append("Size: ").append(variant.getSize());
                        }
                        if (variant.getColor() != null) {
                                if (variantInfo.length() > 0)
                                        variantInfo.append(", ");
                                variantInfo.append("Color: ").append(variant.getColor());
                        }

                        OrderItem orderItem = OrderItem.builder()
                                        .order(order)
                                        .variant(variant)
                                        .productName(product.getName())
                                        .variantInfo(variantInfo.toString())
                                        .unitPrice(variant.getPrice())
                                        .quantity(cartItem.getQuantity())
                                        .subtotal(subtotal)
                                        .build();

                        orderItems.add(orderItem);
                }

                orderItemRepository.saveAll(orderItems);
                order.setItems(orderItems);
                log.info("Created {} order items", orderItems.size());

                // 7. Create initial status history
                OrderStatusHistory statusHistory = OrderStatusHistory.builder()
                                .order(order)
                                .toStatus(OrderStatus.PENDING.name())
                                .note("Order placed successfully")
                                .build();
                statusHistoryRepository.save(statusHistory);

                // 8. Clear cart
                cartItemRepository.deleteByCartId(cart.getId());
                cart.getItems().clear();
                log.info("Cleared cart for session: {}", sessionId);

                // 9. Send order confirmation email (log only)
                emailService.sendOrderConfirmation(order);

                log.info("Checkout completed successfully. Order: {}, Total: {} VND",
                                order.getOrderNumber(), totalAmount);

                return orderMapper.toOrderDTO(order);
        }

        /**
         * Confirm payment (mock) - Update order status and confirm stock reservations
         */
        @Transactional
        public void confirmPayment(String orderNumber) {
                log.info("Confirming payment for order: {}", orderNumber);

                Order order = orderRepository.findByOrderNumber(orderNumber)
                                .orElseThrow(() -> new OrderNotFoundException("orderNumber", orderNumber));

                // Can only confirm PENDING orders
                if (order.getOrderStatus() != OrderStatus.PENDING) {
                        throw new IllegalStateException(
                                        "Cannot confirm payment for order with status: " + order.getOrderStatus());
                }

                // Confirm all stock reservations (ACTIVE → CONFIRMED)
                // Note: This assumes cart was already associated with reservations during
                // checkout
                // In real implementation, we'd store cart_id or order_id in reservations
                // For now, we'll just update order status

                // Update order status
                order.setOrderStatus(OrderStatus.CONFIRMED);
                orderRepository.save(order);

                // Create status history
                OrderStatusHistory statusHistory = OrderStatusHistory.builder()
                                .order(order)
                                .fromStatus(OrderStatus.PENDING.name())
                                .toStatus(OrderStatus.CONFIRMED.name())
                                .note("Payment confirmed")
                                .build();
                statusHistoryRepository.save(statusHistory);

                // Send status update email
                emailService.sendOrderStatusUpdate(order,
                                "Your payment has been confirmed. We're preparing your order for shipment.");

                log.info("Payment confirmed for order: {}", orderNumber);
        }

        /**
         * Generate unique order number
         * Format: ORD-YYYYMMDD-XXXXX
         */
        private String generateOrderNumber() {
                String dateStr = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
                int sequence = 10000 + random.nextInt(90000); // Random 5-digit number
                return String.format("ORD-%s-%05d", dateStr, sequence);
        }
}
