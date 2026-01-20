package com.tanhdev.ecommercebackend.mapper;

import com.tanhdev.ecommercebackend.domain.entity.*;
import com.tanhdev.ecommercebackend.dto.response.*;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class ProductMapper {

    public CategoryDTO toCategoryDTO(Category category) {
        if (category == null)
            return null;

        return CategoryDTO.builder()
                .id(category.getId())
                .name(category.getName())
                .slug(category.getSlug())
                .build();
    }

    public ProductImageDTO toProductImageDTO(ProductImage image) {
        return ProductImageDTO.builder()
                .id(image.getId())
                .url(image.getUrl())
                .displayOrder(image.getDisplayOrder())
                .build();
    }

    public ProductVariantDTO toProductVariantDTO(ProductVariant variant) {
        return ProductVariantDTO.builder()
                .id(variant.getId())
                .sku(variant.getSku())
                .size(variant.getSize())
                .color(variant.getColor())
                .price(variant.getPrice())
                .stockQuantity(variant.getStockQuantity())
                .inStock(variant.getStockQuantity() > 0)
                .build();
    }

    public ProductSummaryDTO toProductSummaryDTO(Product product) {
        return ProductSummaryDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .slug(product.getSlug())
                .basePrice(product.getBasePrice())
                .thumbnailUrl(product.getImages().isEmpty() ? null : product.getImages().get(0).getUrl())
                .category(toCategoryDTO(product.getCategory()))
                .totalVariants(product.getVariants().size())
                .availableStock(product.getVariants().stream()
                        .mapToInt(ProductVariant::getStockQuantity)
                        .sum())
                .build();
    }

    public ProductDetailDTO toProductDetailDTO(Product product) {
        return ProductDetailDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .slug(product.getSlug())
                .description(product.getDescription())
                .basePrice(product.getBasePrice())
                .isActive(product.getIsActive())
                .category(toCategoryDTO(product.getCategory()))
                .images(product.getImages().stream()
                        .map(this::toProductImageDTO)
                        .collect(Collectors.toList()))
                .variants(product.getVariants().stream()
                        .map(this::toProductVariantDTO)
                        .collect(Collectors.toList()))
                .build();
    }

    public <T> PageResponse<T> toPageResponse(Page<T> page) {
        return PageResponse.<T>builder()
                .content(page.getContent())
                .pageNumber(page.getNumber())
                .pageSize(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }
}
