package com.menuly.api.catalog.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.menuly.api.catalog.entity.Product;
import com.menuly.api.catalog.entity.ProductOption;
import com.menuly.api.catalog.entity.ProductOptionValue;
import com.menuly.api.catalog.infrastructure.persistence.entity.CategoryJpaEntity;
import com.menuly.api.catalog.infrastructure.persistence.repository.SpringDataCategoryRepository;
import com.menuly.api.catalog.mapper.ProductMapper;
import com.menuly.api.catalog.mapper.ProductOptionMapper;
import com.menuly.api.catalog.mapper.ProductOptionValueMapper;
import com.menuly.api.catalog.repository.ProductOptionRepository;
import com.menuly.api.catalog.repository.ProductOptionValueRepository;
import com.menuly.api.catalog.repository.ProductRepository;
import com.menuly.api.catalog.v1.dto.ProductOptionResponse;
import com.menuly.api.catalog.v1.dto.ProductOptionValueResponse;
import com.menuly.api.catalog.v1.dto.ProductRequest;
import com.menuly.api.catalog.v1.dto.ProductResponse;
import com.menuly.api.security.TenantContextHolder;
import com.menuly.api.tenant.repository.TenantRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final SpringDataCategoryRepository categoryRepository;
    private final ProductOptionRepository productOptionRepository;
    private final ProductOptionValueRepository productOptionValueRepository;
    private final TenantRepository tenantRepository;
    private final ProductMapper productMapper;
    private final ProductOptionMapper productOptionMapper;
    private final ProductOptionValueMapper productOptionValueMapper;

    // ==========================================
    // TENANT ADMIN OPERATIONS (Uses Context)
    // ==========================================

    @Transactional
    public ProductResponse.Detail createProduct(ProductRequest.Create request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Creating product for tenantId (from context): {}, name: {}", tenantId, request.getName());

        if (!tenantRepository.existsById(tenantId)) {
            throw new RuntimeException("Tenant not found with id: " + tenantId);
        }

        CategoryJpaEntity category = categoryRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getCategoryId(), tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + request.getCategoryId() + " for tenant: " + tenantId));

        Product product = productMapper.toEntity(tenantId, category, request);
        Product savedProduct = productRepository.save(product);
        return productMapper.toDetail(savedProduct);
    }

    public ProductResponse.Detail getProductByIdForTenant(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Fetching product by id: {} for tenantId (from context): {}", id, tenantId);
        Product product = productRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id + " for tenant: " + tenantId));

        List<ProductOptionResponse.Detail> optionDetails = getProductOptionsWithValues(tenantId, id);
        return productMapper.toDetail(product, optionDetails);
    }

    public List<ProductResponse.Detail> getProductsForTenant(ProductRequest.Search search) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Fetching products for tenantId (from context): {} with search criteria", tenantId);
        List<Product> products;
        if (search != null && (search.getCategoryId() != null || 
                               org.springframework.util.StringUtils.hasText(search.getName()) || 
                               search.getMinPrice() != null || 
                               search.getMaxPrice() != null || 
                               search.getIsAvailable() != null)) {
            products = productRepository.searchProducts(
                    tenantId,
                    search.getCategoryId(),
                    search.getName(),
                    search.getMinPrice(),
                    search.getMaxPrice(),
                    search.getIsAvailable()
            );
        } else {
            products = productRepository.findByTenantIdAndIsDeletedFalse(tenantId);
        }
        return products.stream()
                .map(product -> {
                    List<ProductOptionResponse.Detail> optionDetails = getProductOptionsWithValues(tenantId, product.getId());
                    return productMapper.toDetail(product, optionDetails);
                })
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductResponse.Detail updateProduct(UUID id, ProductRequest.Update request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Updating product with id: {} for tenantId (from context): {}", id, tenantId);

        Product product = productRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id + " for tenant: " + tenantId));

        CategoryJpaEntity category = categoryRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getCategoryId(), tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + request.getCategoryId() + " for tenant: " + tenantId));

        product.setCategory(category);
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setImageUrl(request.getImageUrl());
        product.setAvailable(request.getIsAvailable());

        Product updatedProduct = productRepository.save(product);
        return productMapper.toDetail(updatedProduct);
    }

    @Transactional
    public void deleteProduct(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Soft deleting product with id: {} for tenantId (from context): {}", id, tenantId);

        Product product = productRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id + " for tenant: " + tenantId));

        product.setDeleted(true);
        productRepository.save(product);
    }

    // ==========================================
    // PUBLIC OPERATIONS (Uses Path Param)
    // ==========================================

    public ProductResponse.Detail getProductByIdForPublic(UUID tenantId, UUID id) {
        log.info("Public: Fetching product by id: {} for tenantId: {}", id, tenantId);
        Product product = productRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id + " for tenant: " + tenantId));

        List<ProductOptionResponse.Detail> optionDetails = getProductOptionsWithValues(tenantId, id);
        return productMapper.toDetail(product, optionDetails);
    }

    public List<ProductResponse.Detail> getProductsForPublic(UUID tenantId, ProductRequest.Search search) {
        log.info("Public: Fetching products for tenantId: {}", tenantId);
        List<Product> products;
        if (search != null && (search.getCategoryId() != null || 
                               org.springframework.util.StringUtils.hasText(search.getName()) || 
                               search.getMinPrice() != null || 
                               search.getMaxPrice() != null || 
                               search.getIsAvailable() != null)) {
            products = productRepository.searchProducts(
                    tenantId,
                    search.getCategoryId(),
                    search.getName(),
                    search.getMinPrice(),
                    search.getMaxPrice(),
                    search.getIsAvailable()
            );
        } else {
            products = productRepository.findByTenantIdAndIsDeletedFalse(tenantId);
        }
        return products.stream()
                .map(product -> {
                    List<ProductOptionResponse.Detail> optionDetails = getProductOptionsWithValues(tenantId, product.getId());
                    return productMapper.toDetail(product, optionDetails);
                })
                .collect(Collectors.toList());
    }

    private List<ProductOptionResponse.Detail> getProductOptionsWithValues(UUID tenantId, UUID productId) {
        List<ProductOption> options = productOptionRepository.findByProductIdAndTenantIdAndIsDeletedFalse(productId, tenantId);
        return options.stream()
                .map(option -> {
                    List<ProductOptionValue> values = productOptionValueRepository.findByOptionIdAndTenantIdAndIsDeletedFalse(option.getId(), tenantId);
                    List<ProductOptionValueResponse.Detail> valueDetails = values.stream()
                            .map(productOptionValueMapper::toDetail)
                            .collect(Collectors.toList());
                    return productOptionMapper.toDetail(option, valueDetails);
                })
                .collect(Collectors.toList());
    }
}
