package com.menuly.api.catalog.infrastructure.persistence.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.menuly.api.catalog.infrastructure.persistence.entity.ProductJpaEntity;

public interface SpringDataProductRepository extends JpaRepository<ProductJpaEntity, UUID> {

    Optional<ProductJpaEntity> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    List<ProductJpaEntity> findByTenantIdAndIsDeletedFalse(UUID tenantId);

    List<ProductJpaEntity> findByCategoryIdAndTenantIdAndIsDeletedFalse(UUID categoryId, UUID tenantId);

    @Query("SELECT p FROM ProductJpaEntity p WHERE p.tenantId = :tenantId AND p.isDeleted = false " +
           "AND (:categoryId IS NULL OR p.category.id = :categoryId) " +
           "AND (:name IS NULL OR LOWER(p.name) LIKE :name) " +
           "AND (:minPrice IS NULL OR p.price >= :minPrice) " +
           "AND (:maxPrice IS NULL OR p.price <= :maxPrice) " +
           "AND (:isAvailable IS NULL OR p.isAvailable = :isAvailable)")
    List<ProductJpaEntity> searchProducts(@Param("tenantId") UUID tenantId,
                                         @Param("categoryId") UUID categoryId,
                                         @Param("name") String name,
                                         @Param("minPrice") BigDecimal minPrice,
                                         @Param("maxPrice") BigDecimal maxPrice,
                                         @Param("isAvailable") Boolean isAvailable);
}
