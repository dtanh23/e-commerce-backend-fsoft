package com.tanhdev.ecommercebackend.service;

import com.tanhdev.ecommercebackend.domain.entity.Category;
import com.tanhdev.ecommercebackend.dto.response.CategoryDTO;
import com.tanhdev.ecommercebackend.exception.ResourceNotFoundException;
import com.tanhdev.ecommercebackend.mapper.ProductMapper;
import com.tanhdev.ecommercebackend.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(productMapper::toCategoryDTO)
                .collect(Collectors.toList());
    }

    public CategoryDTO getCategoryBySlug(String slug) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Category", "slug", slug));

        return productMapper.toCategoryDTO(category);
    }
}
