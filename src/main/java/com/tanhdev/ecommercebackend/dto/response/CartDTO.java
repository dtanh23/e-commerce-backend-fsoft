package com.tanhdev.ecommercebackend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartDTO {
    private Long cartId;
    private String sessionId;
    private List<CartItemDTO> items;
    private Integer totalItems; // Sum of quantities
    private BigDecimal totalAmount; // Sum of subtotals
}
