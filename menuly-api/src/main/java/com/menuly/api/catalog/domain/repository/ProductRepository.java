package com.menuly.api.catalog.domain.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.menuly.api.catalog.domain.model.Product;

public interface ProductRepository {
    Product save(Product product);
    Optional<Product> findByIdAndTenantId(UUID id, UUID tenantId);
    List<Product> findByTenantId(UUID tenantId);
    List<Product> findByCategoryIdAndTenantId(UUID categoryId, UUID tenantId);
    List<Product> searchProducts(UUID tenantId, UUID categoryId, String name, BigDecimal minPrice, BigDecimal maxPrice, Boolean isAvailable);
}
