package com.menuly.api.tenant.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.menuly.api.tenant.entity.TableSession;
import com.menuly.api.tenant.entity.enums.SessionStatus;

@Repository
public interface TableSessionRepository extends JpaRepository<TableSession, UUID> {
    List<TableSession> findByTenantIdAndIsDeletedFalse(UUID tenantId);
    Optional<TableSession> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);
    Optional<TableSession> findByTableIdAndSessionStatusAndIsDeletedFalse(UUID tableId, SessionStatus sessionStatus);
}
