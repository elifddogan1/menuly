package com.menuly.api.catalog.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.menuly.api.catalog.infrastructure.persistence.entity.ProductOptionValueJpaEntity;

public interface SpringDataProductOptionValueRepository extends JpaRepository<ProductOptionValueJpaEntity, UUID> {

    List<ProductOptionValueJpaEntity> findByOptionIdAndTenantIdAndIsDeletedFalse(UUID optionId, UUID tenantId);

    Optional<ProductOptionValueJpaEntity> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);
}
