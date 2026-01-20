package com.tanhdev.ecommercebackend.service;

import com.tanhdev.ecommercebackend.domain.entity.Product;
import com.tanhdev.ecommercebackend.dto.request.ProductFilterRequest;
import com.tanhdev.ecommercebackend.dto.response.PageResponse;
import com.tanhdev.ecommercebackend.dto.response.ProductDetailDTO;
import com.tanhdev.ecommercebackend.dto.response.ProductSummaryDTO;
import com.tanhdev.ecommercebackend.exception.ResourceNotFoundException;
import com.tanhdev.ecommercebackend.mapper.ProductMapper;
import com.tanhdev.ecommercebackend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public PageResponse<ProductSummaryDTO> getProducts(ProductFilterRequest request) {
        Pageable pageable = createPageable(request);

        Page<Product> productPage;

        if (request.getCategoryId() != null || request.getMinPrice() != null || request.getMaxPrice() != null) {
            productPage = productRepository.findByFilters(
                    request.getCategoryId(),
                    request.getMinPrice(),
                    request.getMaxPrice(),
                    pageable);
        } else {
            productPage = productRepository.findByIsActiveTrue(pageable);
        }

        Page<ProductSummaryDTO> dtoPage = productPage.map(productMapper::toProductSummaryDTO);
        return productMapper.toPageResponse(dtoPage);
    }

    public ProductDetailDTO getProductBySlug(String slug) {
        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "slug", slug));

        return productMapper.toProductDetailDTO(product);
    }

    public ProductDetailDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", id));

        return productMapper.toProductDetailDTO(product);
    }

    private Pageable createPageable(ProductFilterRequest request) {
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt"); // Default: newest

        if (request.getSort() != null) {
            switch (request.getSort()) {
                case "price_asc":
                    sort = Sort.by(Sort.Direction.ASC, "basePrice");
                    break;
                case "price_desc":
                    sort = Sort.by(Sort.Direction.DESC, "basePrice");
                    break;
                case "newest":
                    sort = Sort.by(Sort.Direction.DESC, "createdAt");
                    break;
            }
        }

        return PageRequest.of(request.getPage(), request.getSize(), sort);
    }
}
