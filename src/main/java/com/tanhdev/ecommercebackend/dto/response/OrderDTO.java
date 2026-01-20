package com.tanhdev.ecommercebackend.dto.response;

import com.tanhdev.ecommercebackend.domain.enums.OrderStatus;
import com.tanhdev.ecommercebackend.domain.enums.PaymentMethod;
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
public class OrderDTO {
    private Long id;
    private String orderNumber;
    private String trackingToken;
    private OrderStatus status;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String shippingAddress;
    private PaymentMethod paymentMethod;
    private List<OrderItemDTO> items;
    private BigDecimal totalAmount;
    private LocalDateTime createdAt;
}
