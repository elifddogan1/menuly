package com.menuly.api.catalog.repository;

import com.menuly.api.catalog.entity.ProductOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductOptionRepository extends JpaRepository<ProductOption, UUID> {

    List<ProductOption> findByProductIdAndTenantIdAndIsDeletedFalse(UUID productId, UUID tenantId);

    Optional<ProductOption> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);
}
