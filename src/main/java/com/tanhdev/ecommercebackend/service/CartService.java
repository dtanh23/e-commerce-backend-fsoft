package com.tanhdev.ecommercebackend.service;

import com.tanhdev.ecommercebackend.domain.entity.Cart;
import com.tanhdev.ecommercebackend.domain.entity.CartItem;
import com.tanhdev.ecommercebackend.domain.entity.ProductVariant;
import com.tanhdev.ecommercebackend.dto.request.AddToCartRequest;
import com.tanhdev.ecommercebackend.dto.request.UpdateCartItemRequest;
import com.tanhdev.ecommercebackend.dto.response.CartDTO;
import com.tanhdev.ecommercebackend.exception.InsufficientStockException;
import com.tanhdev.ecommercebackend.exception.ResourceNotFoundException;
import com.tanhdev.ecommercebackend.mapper.CartMapper;
import com.tanhdev.ecommercebackend.repository.CartItemRepository;
import com.tanhdev.ecommercebackend.repository.CartRepository;
import com.tanhdev.ecommercebackend.repository.ProductVariantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductVariantRepository variantRepository;
    private final CartMapper cartMapper;

    @Transactional
    public CartDTO addToCart(String sessionId, AddToCartRequest request) {
        // Find or create cart
        Cart cart = cartRepository.findBySessionId(sessionId)
                .orElseGet(() -> createNewCart(sessionId));

        // Find variant
        ProductVariant variant = variantRepository.findById(request.getVariantId())
                .orElseThrow(() -> new ResourceNotFoundException("ProductVariant", "id", request.getVariantId()));

        // Check stock availability
        if (variant.getStockQuantity() < request.getQuantity()) {
            throw new InsufficientStockException(
                    variant.getId(),
                    request.getQuantity(),
                    variant.getStockQuantity());
        }

        // Check if item already exists in cart
        CartItem cartItem = cartItemRepository.findByCartIdAndVariantId(cart.getId(), variant.getId())
                .orElse(null);

        if (cartItem != null) {
            // Update existing item quantity
            int newQuantity = cartItem.getQuantity() + request.getQuantity();

            // Re-check stock for total quantity
            if (variant.getStockQuantity() < newQuantity) {
                throw new InsufficientStockException(
                        variant.getId(),
                        newQuantity,
                        variant.getStockQuantity());
            }

            cartItem.setQuantity(newQuantity);
            cartItemRepository.save(cartItem);
        } else {
            // Create new cart item
            cartItem = CartItem.builder()
                    .cart(cart)
                    .variant(variant)
                    .quantity(request.getQuantity())
                    .build();
            cartItemRepository.save(cartItem);
            cart.getItems().add(cartItem);
        }

        return cartMapper.toCartDTO(cart);
    }

    @Transactional(readOnly = true)
    public CartDTO getCart(String sessionId) {
        Cart cart = cartRepository.findBySessionId(sessionId)
                .orElseGet(() -> createEmptyCart(sessionId));

        return cartMapper.toCartDTO(cart);
    }

    @Transactional
    public CartDTO updateCartItem(String sessionId, Long cartItemId, UpdateCartItemRequest request) {
        Cart cart = cartRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "sessionId", sessionId));

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", cartItemId));

        // Verify cart item belongs to this cart
        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new IllegalArgumentException("Cart item does not belong to this cart");
        }

        // Check stock availability
        ProductVariant variant = cartItem.getVariant();
        if (variant.getStockQuantity() < request.getQuantity()) {
            throw new InsufficientStockException(
                    variant.getId(),
                    request.getQuantity(),
                    variant.getStockQuantity());
        }

        cartItem.setQuantity(request.getQuantity());
        cartItemRepository.save(cartItem);

        return cartMapper.toCartDTO(cart);
    }

    @Transactional
    public CartDTO removeCartItem(String sessionId, Long cartItemId) {
        Cart cart = cartRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "sessionId", sessionId));

        CartItem cartItem = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", cartItemId));

        // Verify cart item belongs to this cart
        if (!cartItem.getCart().getId().equals(cart.getId())) {
            throw new IllegalArgumentException("Cart item does not belong to this cart");
        }

        cart.getItems().remove(cartItem);
        cartItemRepository.delete(cartItem);

        return cartMapper.toCartDTO(cart);
    }

    @Transactional
    public void clearCart(String sessionId) {
        Cart cart = cartRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart", "sessionId", sessionId));

        cartItemRepository.deleteByCartId(cart.getId());
        cart.getItems().clear();
    }

    private Cart createNewCart(String sessionId) {
        Cart cart = Cart.builder()
                .sessionId(sessionId)
                .build();
        return cartRepository.save(cart);
    }

    private Cart createEmptyCart(String sessionId) {
        // Return transient cart (not saved to DB)
        return Cart.builder()
                .sessionId(sessionId)
                .build();
    }
}
