package com.menuly.api.catalog.infrastructure.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.menuly.api.catalog.infrastructure.persistence.entity.CategoryJpaEntity;

public interface SpringDataCategoryRepository extends JpaRepository<CategoryJpaEntity, UUID> {

    Optional<CategoryJpaEntity> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    List<CategoryJpaEntity> findByTenantIdAndIsDeletedFalseOrderByDisplayOrderAsc(UUID tenantId);

    @Query("SELECT c FROM CategoryJpaEntity c WHERE c.tenantId = :tenantId AND c.isDeleted = false AND LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%')) ORDER BY c.displayOrder ASC")
    List<CategoryJpaEntity> searchCategories(@Param("tenantId") UUID tenantId, @Param("name") String name);
}