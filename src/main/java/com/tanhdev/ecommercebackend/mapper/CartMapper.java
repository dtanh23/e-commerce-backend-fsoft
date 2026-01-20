package com.tanhdev.ecommercebackend.mapper;

import com.tanhdev.ecommercebackend.domain.entity.Cart;
import com.tanhdev.ecommercebackend.domain.entity.CartItem;
import com.tanhdev.ecommercebackend.dto.response.CartDTO;
import com.tanhdev.ecommercebackend.dto.response.CartItemDTO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Component
public class CartMapper {

    public CartItemDTO toCartItemDTO(CartItem cartItem) {
        var variant = cartItem.getVariant();
        var product = variant.getProduct();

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

        // Get first image URL
        String imageUrl = product.getImages().isEmpty() ? null : product.getImages().get(0).getUrl();

        BigDecimal subtotal = variant.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));

        return CartItemDTO.builder()
                .id(cartItem.getId())
                .variantId(variant.getId())
                .productName(product.getName())
                .variantInfo(variantInfo.toString())
                .unitPrice(variant.getPrice())
                .quantity(cartItem.getQuantity())
                .subtotal(subtotal)
                .imageUrl(imageUrl)
                .availableStock(variant.getStockQuantity())
                .build();
    }

    public CartDTO toCartDTO(Cart cart) {
        var items = cart.getItems().stream()
                .map(this::toCartItemDTO)
                .collect(Collectors.toList());

        int totalItems = items.stream()
                .mapToInt(CartItemDTO::getQuantity)
                .sum();

        BigDecimal totalAmount = items.stream()
                .map(CartItemDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartDTO.builder()
                .cartId(cart.getId())
                .sessionId(cart.getSessionId())
                .items(items)
                .totalItems(totalItems)
                .totalAmount(totalAmount)
                .build();
    }
}
