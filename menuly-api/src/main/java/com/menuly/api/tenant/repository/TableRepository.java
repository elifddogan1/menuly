package com.menuly.api.tenant.repository;

import com.menuly.api.tenant.entity.Table;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TableRepository extends JpaRepository<Table, UUID> {
    List<Table> findByTenantIdAndIsDeletedFalse(UUID tenantId);
    Optional<Table> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);
    Optional<Table> findByTenantIdAndQrHashAndIsDeletedFalse(UUID tenantId, String qrHash);
}
