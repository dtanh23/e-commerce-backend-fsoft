package com.tanhdev.ecommercebackend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Product summary for listing pages
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSummaryDTO {
    private Long id;
    private String name;
    private String slug;
    private BigDecimal basePrice;
    private String thumbnailUrl; // First image
    private CategoryDTO category;
    private Integer totalVariants;
    private Integer availableStock; // Sum of all variants stock
}
