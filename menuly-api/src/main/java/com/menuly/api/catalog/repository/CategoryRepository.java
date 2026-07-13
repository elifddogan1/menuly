package com.menuly.api.catalog.repository;

import com.menuly.api.catalog.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {

    List<Category> findByTenantIdAndIsDeletedFalseOrderByDisplayOrderAsc(UUID tenantId);

    Optional<Category> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);

    @Query("SELECT c FROM Category c WHERE c.tenantId = :tenantId AND c.isDeleted = false " +
           "AND (:name IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
           "ORDER BY c.displayOrder ASC")
    List<Category> searchCategories(@Param("tenantId") UUID tenantId,
                                    @Param("name") String name);
}
