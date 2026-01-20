package com.tanhdev.ecommercebackend.service;

import com.tanhdev.ecommercebackend.domain.entity.Order;
import com.tanhdev.ecommercebackend.domain.entity.OrderItem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Slf4j
@Service
public class EmailService {

    /**
     * Send order confirmation email (Log-only implementation for Phase 1)
     * In production, this would integrate with SendGrid, AWS SES, etc.
     */
    public void sendOrderConfirmation(Order order) {
        String trackingUrl = "http://localhost:8080/api/v1/orders/track/" + order.getTrackingToken();

        log.info("=".repeat(80));
        log.info("📧 ORDER CONFIRMATION EMAIL");
        log.info("=".repeat(80));
        log.info("To: {}", order.getCustomerEmail());
        log.info("Subject: Order Confirmation - {}", order.getOrderNumber());
        log.info("");
        log.info("Dear {},", order.getCustomerName());
        log.info("");
        log.info("Thank you for your order!");
        log.info("");
        log.info("Order Number: {}", order.getOrderNumber());
        log.info("Order Status: {}", order.getOrderStatus());
        log.info("Payment Method: {}", order.getPaymentMethod());
        log.info("Total Amount: {} VND", order.getTotalAmount());
        log.info("");
        log.info("Shipping Address:");
        log.info("{}", order.getShippingAddress());
        log.info("");
        log.info("Order Items:");
        for (OrderItem item : order.getItems()) {
            log.info("  - {} x{} @ {} VND = {} VND",
                    item.getProductName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getSubtotal());
        }
        log.info("");
        log.info("Track your order: {}", trackingUrl);
        log.info("");
        log.info("We'll notify you when your order ships.");
        log.info("");
        log.info("Thank you for shopping with us!");
        log.info("=".repeat(80));
    }

    /**
     * Send order status update email
     */
    public void sendOrderStatusUpdate(Order order, String statusMessage) {
        log.info("=".repeat(80));
        log.info("📧 ORDER STATUS UPDATE EMAIL");
        log.info("=".repeat(80));
        log.info("To: {}", order.getCustomerEmail());
        log.info("Subject: Order {} - Status Update", order.getOrderNumber());
        log.info("");
        log.info("Dear {},", order.getCustomerName());
        log.info("");
        log.info("Your order {} has been updated:", order.getOrderNumber());
        log.info("New Status: {}", order.getOrderStatus());
        log.info("");
        log.info("{}", statusMessage);
        log.info("");
        log.info("Track your order: http://localhost:8080/api/v1/orders/track/{}", order.getTrackingToken());
        log.info("=".repeat(80));
    }
}
