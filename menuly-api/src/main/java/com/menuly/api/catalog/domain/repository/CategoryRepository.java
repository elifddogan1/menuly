package com.menuly.api.catalog.domain.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.menuly.api.catalog.domain.model.Category;

public interface CategoryRepository {
    Category save(Category category);
    Optional<Category> findByIdAndTenantId(UUID id, UUID tenantId);
    List<Category> findByTenantIdOrdered(UUID tenantId);
    List<Category> searchByTenantIdAndName(UUID tenantId, String name);
}