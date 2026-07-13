package com.menuly.api.catalog.service;

import com.menuly.api.catalog.entity.Category;
import com.menuly.api.catalog.entity.Product;
import com.menuly.api.catalog.entity.ProductOption;
import com.menuly.api.catalog.entity.ProductOptionValue;
import com.menuly.api.catalog.mapper.ProductMapper;
import com.menuly.api.catalog.mapper.ProductOptionMapper;
import com.menuly.api.catalog.mapper.ProductOptionValueMapper;
import com.menuly.api.catalog.repository.CategoryRepository;
import com.menuly.api.catalog.repository.ProductOptionRepository;
import com.menuly.api.catalog.repository.ProductOptionValueRepository;
import com.menuly.api.catalog.repository.ProductRepository;
import com.menuly.api.catalog.v1.dto.ProductOptionResponse;
import com.menuly.api.catalog.v1.dto.ProductOptionValueResponse;
import com.menuly.api.catalog.v1.dto.ProductRequest;
import com.menuly.api.catalog.v1.dto.ProductResponse;
import com.menuly.api.tenant.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductOptionRepository productOptionRepository;
    private final ProductOptionValueRepository productOptionValueRepository;
    private final TenantRepository tenantRepository;
    private final ProductMapper productMapper;
    private final ProductOptionMapper productOptionMapper;
    private final ProductOptionValueMapper productOptionValueMapper;

    @Transactional
    public ProductResponse.Detail createProduct(UUID tenantId, ProductRequest.Create request) {
        log.info("Creating product for tenantId: {}, name: {}", tenantId, request.getName());

        if (!tenantRepository.existsById(tenantId)) {
            throw new RuntimeException("Tenant not found with id: " + tenantId);
        }

        Category category = categoryRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getCategoryId(), tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + request.getCategoryId() + " for tenant: " + tenantId));

        Product product = productMapper.toEntity(tenantId, category, request);
        Product savedProduct = productRepository.save(product);
        return productMapper.toDetail(savedProduct);
    }

    public ProductResponse.Detail getProductById(UUID tenantId, UUID id) {
        log.info("Fetching product by id: {} for tenantId: {}", id, tenantId);
        Product product = productRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id + " for tenant: " + tenantId));

        List<ProductOptionResponse.Detail> optionDetails = getProductOptionsWithValues(tenantId, id);
        return productMapper.toDetail(product, optionDetails);
    }

    public List<ProductResponse.Detail> getProducts(UUID tenantId, ProductRequest.Search search) {
        log.info("Fetching products for tenantId: {} with search criteria", tenantId);
        List<Product> products;
        if (search != null) {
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
                .map(productMapper::toDetail)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductResponse.Detail updateProduct(UUID tenantId, UUID id, ProductRequest.Update request) {
        log.info("Updating product with id: {} for tenantId: {}", id, tenantId);

        Product product = productRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id + " for tenant: " + tenantId));

        Category category = categoryRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getCategoryId(), tenantId)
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
    public void deleteProduct(UUID tenantId, UUID id) {
        log.info("Soft deleting product with id: {} for tenantId: {}", id, tenantId);

        Product product = productRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id + " for tenant: " + tenantId));

        product.setDeleted(true);
        productRepository.save(product);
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
