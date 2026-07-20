package com.menuly.api.catalog.domain.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.menuly.api.catalog.domain.model.ProductOption;

public interface ProductOptionRepository {
    ProductOption save(ProductOption option);
    Optional<ProductOption> findByIdAndTenantId(UUID id, UUID tenantId);
    List<ProductOption> findByProductIdAndTenantId(UUID productId, UUID tenantId);
}
