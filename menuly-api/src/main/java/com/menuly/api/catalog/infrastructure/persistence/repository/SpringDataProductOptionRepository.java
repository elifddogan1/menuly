package com.menuly.api.catalog.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.menuly.api.catalog.infrastructure.persistence.entity.ProductOptionJpaEntity;

public interface SpringDataProductOptionRepository extends JpaRepository<ProductOptionJpaEntity, UUID> {

    List<ProductOptionJpaEntity> findByProductIdAndTenantIdAndIsDeletedFalse(UUID productId, UUID tenantId);

    Optional<ProductOptionJpaEntity> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);
}
