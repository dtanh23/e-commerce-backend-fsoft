package com.tanhdev.ecommercebackend.dto.response;

import com.tanhdev.ecommercebackend.domain.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderTrackingDTO {
    private String orderNumber;
    private OrderStatus status;
    private String customerName;
    private String shippingAddress;
    private List<OrderItemDTO> items;
    private BigDecimal totalAmount;
    private List<OrderStatusHistoryDTO> statusHistory;
    private LocalDateTime estimatedDelivery;
    private LocalDateTime createdAt;
}
