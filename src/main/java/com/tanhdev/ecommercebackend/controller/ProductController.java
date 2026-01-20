package com.tanhdev.ecommercebackend.controller;

import com.tanhdev.ecommercebackend.dto.request.ProductFilterRequest;
import com.tanhdev.ecommercebackend.dto.response.PageResponse;
import com.tanhdev.ecommercebackend.dto.response.ProductDetailDTO;
import com.tanhdev.ecommercebackend.dto.response.ProductSummaryDTO;
import com.tanhdev.ecommercebackend.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Product catalog APIs")
public class ProductController {

    private final ProductService productService;

    @GetMapping
    @Operation(summary = "Get products with filters and pagination")
    public ResponseEntity<PageResponse<ProductSummaryDTO>> getProducts(
            @Parameter(description = "Category ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "Minimum price") @RequestParam(required = false) BigDecimal minPrice,
            @Parameter(description = "Maximum price") @RequestParam(required = false) BigDecimal maxPrice,
            @Parameter(description = "Sort by: price_asc, price_desc, newest") @RequestParam(required = false) String sort,
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "20") Integer size) {
        ProductFilterRequest request = ProductFilterRequest.builder()
                .categoryId(categoryId)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .sort(sort)
                .page(page)
                .size(size)
                .build();

        return ResponseEntity.ok(productService.getProducts(request));
    }

    @GetMapping("/{slug}")
    @Operation(summary = "Get product detail by slug")
    public ResponseEntity<ProductDetailDTO> getProductBySlug(@PathVariable String slug) {
        return ResponseEntity.ok(productService.getProductBySlug(slug));
    }

    @GetMapping("/id/{id}")
    @Operation(summary = "Get product detail by ID")
    public ResponseEntity<ProductDetailDTO> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getProductById(id));
    }
}
