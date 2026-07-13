package com.menuly.api.catalog.repository;

import com.menuly.api.catalog.entity.ProductOptionValue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductOptionValueRepository extends JpaRepository<ProductOptionValue, UUID> {

    List<ProductOptionValue> findByOptionIdAndTenantIdAndIsDeletedFalse(UUID optionId, UUID tenantId);

    Optional<ProductOptionValue> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);
}
