package com.menuly.api.tenant.repository;

import com.menuly.api.tenant.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, UUID> {
    List<Tenant> findByIsDeletedFalse();
    Optional<Tenant> findByIdAndIsDeletedFalse(UUID id);
}
