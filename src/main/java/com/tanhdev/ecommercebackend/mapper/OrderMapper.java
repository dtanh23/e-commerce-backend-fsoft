package com.tanhdev.ecommercebackend.mapper;

import com.tanhdev.ecommercebackend.domain.entity.Order;
import com.tanhdev.ecommercebackend.domain.entity.OrderItem;
import com.tanhdev.ecommercebackend.domain.entity.OrderStatusHistory;
import com.tanhdev.ecommercebackend.domain.enums.OrderStatus;
import com.tanhdev.ecommercebackend.dto.response.OrderDTO;
import com.tanhdev.ecommercebackend.dto.response.OrderItemDTO;
import com.tanhdev.ecommercebackend.dto.response.OrderStatusHistoryDTO;
import com.tanhdev.ecommercebackend.dto.response.OrderTrackingDTO;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public OrderItemDTO toOrderItemDTO(OrderItem item) {
        String sku = item.getVariant() != null ? item.getVariant().getSku() : "N/A";

        return OrderItemDTO.builder()
                .id(item.getId())
                .productName(item.getProductName())
                .variantInfo(item.getVariantInfo())
                .sku(sku)
                .unitPrice(item.getUnitPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .build();
    }

    public OrderDTO toOrderDTO(Order order) {
        return OrderDTO.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .trackingToken(order.getTrackingToken())
                .status(order.getOrderStatus())
                .customerName(order.getCustomerName())
                .customerEmail(order.getCustomerEmail())
                .customerPhone(order.getCustomerPhone())
                .shippingAddress(order.getShippingAddress())
                .paymentMethod(order.getPaymentMethod())
                .items(order.getItems().stream()
                        .map(this::toOrderItemDTO)
                        .collect(Collectors.toList()))
                .totalAmount(order.getTotalAmount())
                .createdAt(order.getCreatedAt())
                .build();
    }

    public OrderStatusHistoryDTO toOrderStatusHistoryDTO(OrderStatusHistory history) {
        OrderStatus status = history.getToStatus() != null ? OrderStatus.valueOf(history.getToStatus())
                : OrderStatus.PENDING;

        return OrderStatusHistoryDTO.builder()
                .id(history.getId())
                .status(status)
                .notes(history.getNote())
                .createdAt(history.getCreatedAt())
                .build();
    }

    public OrderTrackingDTO toOrderTrackingDTO(Order order) {
        // Estimate delivery: 5 days from order date
        LocalDateTime estimatedDelivery = order.getCreatedAt().plusDays(5);

        return OrderTrackingDTO.builder()
                .orderNumber(order.getOrderNumber())
                .status(order.getOrderStatus())
                .customerName(order.getCustomerName())
                .shippingAddress(order.getShippingAddress())
                .items(order.getItems().stream()
                        .map(this::toOrderItemDTO)
                        .collect(Collectors.toList()))
                .totalAmount(order.getTotalAmount())
                .statusHistory(order.getStatusHistory().stream()
                        .map(this::toOrderStatusHistoryDTO)
                        .collect(Collectors.toList()))
                .estimatedDelivery(estimatedDelivery)
                .createdAt(order.getCreatedAt())
                .build();
    }

    private String buildVariantInfo(String size, String color) {
        StringBuilder info = new StringBuilder();
        if (size != null && !size.isBlank()) {
            info.append("Size: ").append(size);
        }
        if (color != null && !color.isBlank()) {
            if (info.length() > 0)
                info.append(", ");
            info.append("Color: ").append(color);
        }
        return info.toString();
    }
}
