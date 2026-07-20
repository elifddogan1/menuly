package com.menuly.api.catalog.domain.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.menuly.api.catalog.domain.model.ProductOptionValue;

public interface ProductOptionValueRepository {
    ProductOptionValue save(ProductOptionValue value);
    Optional<ProductOptionValue> findByIdAndTenantId(UUID id, UUID tenantId);
    List<ProductOptionValue> findByOptionIdAndTenantId(UUID optionId, UUID tenantId);
}
