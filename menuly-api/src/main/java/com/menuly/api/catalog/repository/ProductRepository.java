package com.menuly.api.catalog.repository;

import com.menuly.api.catalog.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product, UUID> {

    List<Product> findByTenantIdAndIsDeletedFalse(UUID tenantId);

    Optional<Product> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    List<Product> findByCategoryIdAndTenantIdAndIsDeletedFalse(UUID categoryId, UUID tenantId);

    @Query("SELECT p FROM Product p WHERE p.tenantId = :tenantId AND p.isDeleted = false " +
           "AND (:categoryId IS NULL OR p.category.id = :categoryId) " +
           "AND (:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
           "AND (:minPrice IS NULL OR p.price >= :minPrice) " +
           "AND (:maxPrice IS NULL OR p.price <= :maxPrice) " +
           "AND (:isAvailable IS NULL OR p.isAvailable = :isAvailable)")
    List<Product> searchProducts(@Param("tenantId") UUID tenantId,
                                 @Param("categoryId") UUID categoryId,
                                 @Param("name") String name,
                                 @Param("minPrice") BigDecimal minPrice,
                                 @Param("maxPrice") BigDecimal maxPrice,
                                 @Param("isAvailable") Boolean isAvailable);
}
