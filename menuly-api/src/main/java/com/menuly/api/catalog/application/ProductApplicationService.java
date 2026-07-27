package com.menuly.api.catalog.application;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.menuly.api.catalog.domain.model.Category;
import com.menuly.api.catalog.domain.model.Product;
import com.menuly.api.catalog.domain.model.ProductOption;
import com.menuly.api.catalog.domain.model.ProductOptionValue;
import com.menuly.api.catalog.domain.repository.CategoryRepository;
import com.menuly.api.catalog.domain.repository.ProductOptionRepository;
import com.menuly.api.catalog.domain.repository.ProductOptionValueRepository;
import com.menuly.api.catalog.domain.repository.ProductRepository;
import com.menuly.api.catalog.mapper.ProductMapper;
import com.menuly.api.catalog.mapper.ProductOptionMapper;
import com.menuly.api.catalog.mapper.ProductOptionValueMapper;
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
public class ProductApplicationService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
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

        Category category = categoryRepository.findByIdAndTenantId(request.getCategoryId(), tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + request.getCategoryId() + " for tenant: " + tenantId));

        Product product = new Product(
                tenantId,
                category.getId(),
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getImageUrl(),
                request.getPreparationComplexity() != null ? request.getPreparationComplexity() : 1
        );
        Product savedProduct = productRepository.save(product);
        return productMapper.toDetail(savedProduct, category.getName());
    }

    public ProductResponse.Detail getProductByIdForTenant(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Fetching product by id: {} for tenantId (from context): {}", id, tenantId);
        
        Product product = productRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id + " for tenant: " + tenantId));

        Category category = categoryRepository.findByIdAndTenantId(product.getCategoryId(), tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + product.getCategoryId() + " for tenant: " + tenantId));

        List<ProductOptionResponse.Detail> optionDetails = getProductOptionsWithValues(tenantId, id);
        return productMapper.toDetail(product, category.getName(), optionDetails);
    }

    public List<ProductResponse.Detail> getProductsForTenant(ProductRequest.Search search) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Fetching products for tenantId (from context): {} with search criteria", tenantId);
        
        return getProductsInternal(tenantId, search);
    }

    @Transactional
    public ProductResponse.Detail updateProduct(UUID id, ProductRequest.Update request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Updating product with id: {} for tenantId (from context): {}", id, tenantId);

        Product product = productRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id + " for tenant: " + tenantId));

        Category category = categoryRepository.findByIdAndTenantId(request.getCategoryId(), tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + request.getCategoryId() + " for tenant: " + tenantId));

        product.updateDetails(
                category.getId(),
                request.getName(),
                request.getDescription(),
                request.getPrice(),
                request.getImageUrl(),
                request.getIsAvailable(),
                request.getPreparationComplexity() != null ? request.getPreparationComplexity() : product.getPreparationComplexity()
        );
        Product updatedProduct = productRepository.save(product);
        
        List<ProductOptionResponse.Detail> optionDetails = getProductOptionsWithValues(tenantId, id);
        return productMapper.toDetail(updatedProduct, category.getName(), optionDetails);
    }

    @Transactional
    public void deleteProduct(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Soft deleting product with id: {} for tenantId (from context): {}", id, tenantId);

        Product product = productRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id + " for tenant: " + tenantId));

        product.markAsDeleted();
        productRepository.save(product);
    }

    @Transactional
    public void deactivateProductsByCategoryId(UUID categoryId, UUID tenantId) {
        log.info("Deactivating products for categoryId: {} and tenantId: {}", categoryId, tenantId);
        List<Product> products = productRepository.findByCategoryIdAndTenantId(categoryId, tenantId);
        for (Product product : products) {
            product.markAsDeleted(); // <--- Soft-delete yapar
            productRepository.save(product);
        }
    }



    // ==========================================
    // PUBLIC OPERATIONS (Uses Path Param)
    // ==========================================

    public ProductResponse.Detail getProductByIdForPublic(UUID tenantId, UUID id) {
        log.info("Public: Fetching product by id: {} for tenantId: {}", id, tenantId);
        
        Product product = productRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id + " for tenant: " + tenantId));

        Category category = categoryRepository.findByIdAndTenantId(product.getCategoryId(), tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + product.getCategoryId() + " for tenant: " + tenantId));

        List<ProductOptionResponse.Detail> optionDetails = getProductOptionsWithValues(tenantId, id);
        return productMapper.toDetail(product, category.getName(), optionDetails);
    }

    public List<ProductResponse.Detail> getProductsForPublic(UUID tenantId, ProductRequest.Search search) {
        log.info("Public: Fetching products for tenantId: {}", tenantId);
        return getProductsInternal(tenantId, search);
    }

    // Common query helper
    private List<ProductResponse.Detail> getProductsInternal(UUID tenantId, ProductRequest.Search search) {
        List<Product> products;
        if (search != null && (search.getCategoryId() != null || 
                               StringUtils.hasText(search.getName()) || 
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
            products = productRepository.findByTenantId(tenantId);
        }
        return products.stream()
                .map(product -> {
                    Category category = categoryRepository.findByIdAndTenantId(product.getCategoryId(), tenantId)
                            .orElseThrow(() -> new RuntimeException("Category not found with id: " + product.getCategoryId() + " for tenant: " + tenantId));
                    List<ProductOptionResponse.Detail> optionDetails = getProductOptionsWithValues(tenantId, product.getId());
                    return productMapper.toDetail(product, category.getName(), optionDetails);
                })
                .collect(Collectors.toList());
    }

    private List<ProductOptionResponse.Detail> getProductOptionsWithValues(UUID tenantId, UUID productId) {
        List<ProductOption> options = productOptionRepository.findByProductIdAndTenantId(productId, tenantId);
        return options.stream()
                .map(option -> {
                    List<ProductOptionValue> values = productOptionValueRepository.findByOptionIdAndTenantId(option.getId(), tenantId);
                    List<ProductOptionValueResponse.Detail> valueDetails = values.stream()
                            .map(productOptionValueMapper::toDetail)
                            .collect(Collectors.toList());
                    return productOptionMapper.toDetail(option, valueDetails);
                })
                .collect(Collectors.toList());
    }
}
