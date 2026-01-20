package com.tanhdev.ecommercebackend.controller;

import com.tanhdev.ecommercebackend.domain.enums.OrderStatus;
import com.tanhdev.ecommercebackend.dto.response.OrderDTO;
import com.tanhdev.ecommercebackend.dto.response.OrderTrackingDTO;
import com.tanhdev.ecommercebackend.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order tracking and management APIs")
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/track/{trackingToken}")
    @Operation(summary = "Track order (Public API)", description = "Track order status using tracking token - no authentication required")
    public ResponseEntity<OrderTrackingDTO> trackOrder(@PathVariable String trackingToken) {
        OrderTrackingDTO tracking = orderService.trackOrder(trackingToken);
        return ResponseEntity.ok(tracking);
    }

    @GetMapping("/{orderNumber}")
    @Operation(summary = "Get order by order number")
    public ResponseEntity<OrderDTO> getOrder(@PathVariable String orderNumber) {
        OrderDTO order = orderService.getOrderByNumber(orderNumber);
        return ResponseEntity.ok(order);
    }

    @GetMapping("/admin/orders")
    @Operation(summary = "Get all orders with filters (Admin)", description = "Get paginated list of orders with optional filtering by status and date range")
    public ResponseEntity<Page<OrderDTO>> getAllOrders(
            @Parameter(description = "Filter by order status") @RequestParam(required = false) OrderStatus status,

            @Parameter(description = "Filter from date (ISO format)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,

            @Parameter(description = "Filter to date (ISO format)") @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,

            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<OrderDTO> orders = orderService.getAllOrders(status, fromDate, toDate, page, size);
        return ResponseEntity.ok(orders);
    }

    @PutMapping("/admin/orders/{orderNumber}/status")
    @Operation(summary = "Update order status (Admin)")
    public ResponseEntity<OrderDTO> updateOrderStatus(
            @PathVariable String orderNumber,
            @RequestParam OrderStatus status,
            @RequestParam(required = false) String notes) {

        OrderDTO order = orderService.updateOrderStatus(orderNumber, status, notes);
        return ResponseEntity.ok(order);
    }
}
