package com.menuly.api.catalog.infrastructure.persistence;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.menuly.api.catalog.domain.model.Product;
import com.menuly.api.catalog.domain.repository.ProductRepository;
import com.menuly.api.catalog.infrastructure.persistence.entity.CategoryJpaEntity;
import com.menuly.api.catalog.infrastructure.persistence.entity.ProductJpaEntity;
import com.menuly.api.catalog.infrastructure.persistence.repository.SpringDataCategoryRepository;
import com.menuly.api.catalog.infrastructure.persistence.repository.SpringDataProductRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProductRepositoryAdapter implements ProductRepository {

    private final SpringDataProductRepository springDataRepository;
    private final SpringDataCategoryRepository categoryRepository;

    @Override
    public Product save(Product product) {
        ProductJpaEntity entity = springDataRepository.findById(product.getId())
                .orElseGet(() -> {
                    CategoryJpaEntity category = categoryRepository.findById(product.getCategoryId())
                            .orElseThrow(() -> new RuntimeException("Category not found with id: " + product.getCategoryId()));
                    return ProductJpaEntity.builder()
                            .category(category)
                            .build();
                });

        if (!entity.getCategory().getId().equals(product.getCategoryId())) {
            CategoryJpaEntity category = categoryRepository.findById(product.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found with id: " + product.getCategoryId()));
            entity.setCategory(category);
        }

        entity.setId(product.getId());
        entity.setTenantId(product.getTenantId());
        entity.setName(product.getName());
        entity.setDescription(product.getDescription());
        entity.setPrice(product.getPrice());
        entity.setImageUrl(product.getImageUrl());
        entity.setAvailable(product.isAvailable());
        entity.setDeleted(product.isDeleted());
        entity.setPreparationComplexity(product.getPreparationComplexity());

        ProductJpaEntity saved = springDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Product> findByIdAndTenantId(UUID id, UUID tenantId) {
        return springDataRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .map(this::toDomain);
    }

    @Override
    public List<Product> findByTenantId(UUID tenantId) {
        return springDataRepository.findByTenantIdAndIsDeletedFalse(tenantId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> findByCategoryIdAndTenantId(UUID categoryId, UUID tenantId) {
        return springDataRepository.findByCategoryIdAndTenantIdAndIsDeletedFalse(categoryId, tenantId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> searchProducts(UUID tenantId, UUID categoryId, String name, BigDecimal minPrice, BigDecimal maxPrice, Boolean isAvailable) {
        String searchName = name != null ? "%" + name.toLowerCase() + "%" : null;
        return springDataRepository.searchProducts(tenantId, categoryId, searchName, minPrice, maxPrice, isAvailable)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private Product toDomain(ProductJpaEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Product(
                entity.getId(),
                entity.getTenantId(),
                entity.getCategory().getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getPrice(),
                entity.getImageUrl(),
                entity.isAvailable(),
                entity.isDeleted(),
                entity.getPreparationComplexity()
        );
    }
}
