package com.menuly.api.tenant.service;

import com.menuly.api.security.TenantContextHolder;
import com.menuly.api.tenant.entity.Table;
import com.menuly.api.tenant.entity.TableSession;
import com.menuly.api.tenant.mapper.TableSessionMapper;
import com.menuly.api.tenant.repository.TableRepository;
import com.menuly.api.tenant.repository.TableSessionRepository;
import com.menuly.api.tenant.v1.dto.TableSessionRequest;
import com.menuly.api.tenant.v1.dto.TableSessionResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TableSessionService {

    private final TableSessionRepository tableSessionRepository;
    private final TableRepository tableRepository;
    private final TableSessionMapper tableSessionMapper;

    // ==========================================
    // TENANT ADMIN OPERATIONS (Uses Context)
    // ==========================================

    public List<TableSessionResponse.Detail> getSessionsByTenant() {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Fetching all active table sessions for tenantId (from context): {}", tenantId);
        return tableSessionRepository.findByTenantIdAndIsDeletedFalse(tenantId).stream()
                .map(tableSessionMapper::toDetail)
                .collect(Collectors.toList());
    }

    @Transactional
    public TableSessionResponse.Detail updateSessionStatus(UUID id, TableSessionRequest.UpdateStatus request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Updating table session status for id: {} for tenantId (from context): {}", id, tenantId);

        TableSession session = tableSessionRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Table session not found with id: " + id + " for tenant: " + tenantId));

        session.setSessionStatus(request.getSessionStatus());
        session.setPaymentStatus(request.getPaymentStatus());

        TableSession updatedSession = tableSessionRepository.save(session);
        return tableSessionMapper.toDetail(updatedSession);
    }

    @Transactional
    public void deleteSession(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Soft deleting table session with id: {} for tenantId (from context): {}", id, tenantId);

        TableSession session = tableSessionRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Table session not found with id: " + id + " for tenant: " + tenantId));

        session.setDeleted(true);
        tableSessionRepository.save(session);
    }

    // ==========================================
    // PUBLIC OPERATIONS (Uses Path Param)
    // ==========================================

    @Transactional
    public TableSessionResponse.Detail createSession(UUID tenantId, TableSessionRequest.Create request) {
        log.info("Creating table session for tenantId: {}, tableId: {}", tenantId, request.getTableId());

        Table table = tableRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getTableId(), tenantId)
                .orElseThrow(() -> new RuntimeException("Table not found with id: " + request.getTableId() + " for tenant: " + tenantId));

        TableSession session = tableSessionMapper.toEntity(tenantId, table);
        TableSession savedSession = tableSessionRepository.save(session);
        return tableSessionMapper.toDetail(savedSession);
    }

    public TableSessionResponse.Detail getSessionById(UUID tenantId, UUID id) {
        log.info("Fetching table session by id: {} for tenantId: {}", id, tenantId);
        TableSession session = tableSessionRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Table session not found with id: " + id + " for tenant: " + tenantId));
        return tableSessionMapper.toDetail(session);
    }
}
