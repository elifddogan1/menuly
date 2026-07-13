package com.menuly.api.tenant.repository;

import com.menuly.api.tenant.entity.TableSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TableSessionRepository extends JpaRepository<TableSession, UUID> {
    List<TableSession> findByTenantIdAndIsDeletedFalse(UUID tenantId);
    Optional<TableSession> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);
}
