package com.tanhdev.ecommercebackend.controller;

import com.tanhdev.ecommercebackend.dto.request.CheckoutRequest;
import com.tanhdev.ecommercebackend.dto.response.OrderDTO;
import com.tanhdev.ecommercebackend.service.CheckoutService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Checkout", description = "Checkout and order creation APIs")
public class CheckoutController {

    private final CheckoutService checkoutService;

    @PostMapping("/checkout")
    @Operation(summary = "Checkout cart and create order", description = "Process checkout: reserve stock, create order, clear cart, send confirmation email")
    public ResponseEntity<OrderDTO> checkout(
            @RequestHeader("X-Session-Id") String sessionId,
            @Valid @RequestBody CheckoutRequest request) {

        OrderDTO order = checkoutService.checkout(sessionId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @PostMapping("/orders/{orderNumber}/payment/confirm")
    @Operation(summary = "Confirm payment (mock)", description = "Confirm order payment and update status to CONFIRMED")
    public ResponseEntity<Void> confirmPayment(@PathVariable String orderNumber) {
        checkoutService.confirmPayment(orderNumber);
        return ResponseEntity.ok().build();
    }
}
