package com.menuly.api.tenant.repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.menuly.api.tenant.entity.TableSession;
import com.menuly.api.tenant.entity.enums.PaymentStatus;
import com.menuly.api.tenant.entity.enums.SessionStatus;

@Repository
public interface TableSessionRepository extends JpaRepository<TableSession, UUID> {
    List<TableSession> findByTenantIdAndIsDeletedFalse(UUID tenantId);
    Optional<TableSession> findByIdAndTenantIdAndIsDeletedFalse(UUID id, UUID tenantId);
    Optional<TableSession> findByTableIdAndSessionStatusAndIsDeletedFalse(UUID tableId, SessionStatus sessionStatus);

    @Query("SELECT s FROM TableSession s WHERE s.tenantId = :tenantId AND s.isDeleted = false " +
           "AND (:sessionStatus IS NULL OR s.sessionStatus = :sessionStatus) " +
           "AND (:paymentStatus IS NULL OR s.paymentStatus = :paymentStatus) " +
           "AND (:tableId IS NULL OR s.table.id = :tableId) " +
           "AND (cast(:startDate as OffsetDateTime) IS NULL OR s.createdAt >= :startDate) " +
           "AND (cast(:endDate as OffsetDateTime) IS NULL OR s.createdAt <= :endDate)")
    Page<TableSession> searchSessions(
            @Param("tenantId") UUID tenantId,
            @Param("sessionStatus") SessionStatus sessionStatus,
            @Param("paymentStatus") PaymentStatus paymentStatus,
            @Param("tableId") UUID tableId,
            @Param("startDate") OffsetDateTime startDate,
            @Param("endDate") OffsetDateTime endDate,
            Pageable pageable
    );
}
