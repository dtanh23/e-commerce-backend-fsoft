package com.tanhdev.ecommercebackend.dto.response;

import com.tanhdev.ecommercebackend.domain.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusHistoryDTO {
    private Long id;
    private OrderStatus status;
    private String notes;
    private LocalDateTime createdAt;
}
