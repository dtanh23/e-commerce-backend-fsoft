package com.tanhdev.ecommercebackend.controller;

import com.tanhdev.ecommercebackend.dto.request.AddToCartRequest;
import com.tanhdev.ecommercebackend.dto.request.UpdateCartItemRequest;
import com.tanhdev.ecommercebackend.dto.response.CartDTO;
import com.tanhdev.ecommercebackend.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
@Tag(name = "Shopping Cart", description = "Shopping cart management APIs")
public class CartController {

    private final CartService cartService;

    @PostMapping("/items")
    @Operation(summary = "Add item to cart", description = "Add a product variant to the shopping cart")
    public ResponseEntity<CartDTO> addToCart(
            @Parameter(description = "Session ID for guest cart", required = true) @RequestHeader("X-Session-Id") String sessionId,
            @Valid @RequestBody AddToCartRequest request) {

        CartDTO cart = cartService.addToCart(sessionId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(cart);
    }

    @GetMapping
    @Operation(summary = "Get cart", description = "Retrieve the current shopping cart")
    public ResponseEntity<CartDTO> getCart(
            @Parameter(description = "Session ID for guest cart", required = true) @RequestHeader("X-Session-Id") String sessionId) {

        CartDTO cart = cartService.getCart(sessionId);
        return ResponseEntity.ok(cart);
    }

    @PutMapping("/items/{itemId}")
    @Operation(summary = "Update cart item quantity")
    public ResponseEntity<CartDTO> updateCartItem(
            @RequestHeader("X-Session-Id") String sessionId,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request) {

        CartDTO cart = cartService.updateCartItem(sessionId, itemId, request);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping("/items/{itemId}")
    @Operation(summary = "Remove item from cart")
    public ResponseEntity<CartDTO> removeCartItem(
            @RequestHeader("X-Session-Id") String sessionId,
            @PathVariable Long itemId) {

        CartDTO cart = cartService.removeCartItem(sessionId, itemId);
        return ResponseEntity.ok(cart);
    }

    @DeleteMapping
    @Operation(summary = "Clear cart", description = "Remove all items from cart")
    public ResponseEntity<Void> clearCart(
            @RequestHeader("X-Session-Id") String sessionId) {

        cartService.clearCart(sessionId);
        return ResponseEntity.noContent().build();
    }
}
