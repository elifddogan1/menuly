package com.menuly.api.tenant.service;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.menuly.api.security.TenantContextHolder;
import com.menuly.api.tenant.entity.Table;
import com.menuly.api.tenant.entity.TableSession;
import com.menuly.api.tenant.mapper.TableSessionMapper;
import com.menuly.api.tenant.repository.TableRepository;
import com.menuly.api.tenant.repository.TableSessionRepository;
import com.menuly.api.tenant.entity.enums.SessionStatus;
import com.menuly.api.tenant.v1.dto.TableSessionRequest;
import com.menuly.api.tenant.v1.dto.TableSessionResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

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

    public Page<TableSessionResponse.Detail> searchSessions(TableSessionRequest.Search search) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Searching table sessions for tenantId (from context): {} with filters", tenantId);

        OffsetDateTime start = search.getStartDate() != null
                ? search.getStartDate().atStartOfDay().atOffset(ZoneOffset.UTC)
                : null;
        OffsetDateTime end = search.getEndDate() != null
                ? search.getEndDate().plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC)
                : null;

        Pageable pageable = PageRequest.of(
                search.getPage() != null ? search.getPage() : 0,
                search.getSize() != null ? search.getSize() : 20,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<TableSession> pageResult = tableSessionRepository.searchSessions(
                tenantId,
                search.getSessionStatus(),
                search.getPaymentStatus(),
                search.getTableId(),
                start,
                end,
                pageable
        );

        return pageResult.map(tableSessionMapper::toDetail);
    }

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
        log.info("Creating or retrieving active table session for tenantId: {}, tableId: {}", tenantId, request.getTableId());

        Table table = tableRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getTableId(), tenantId)
                .orElseThrow(() -> new RuntimeException("Table not found with id: " + request.getTableId() + " for tenant: " + tenantId));

        // Check if there is already an active session for this table
        java.util.Optional<TableSession> activeSession = tableSessionRepository
                .findByTableIdAndSessionStatusAndIsDeletedFalse(request.getTableId(), SessionStatus.OPEN);

        if (activeSession.isPresent()) {
            log.info("Found active table session with id: {} for tableId: {}", activeSession.get().getId(), request.getTableId());
            return tableSessionMapper.toDetail(activeSession.get());
        }

        TableSession session = tableSessionMapper.toEntity(tenantId, table);
        TableSession savedSession = tableSessionRepository.save(session);
        return tableSessionMapper.toDetail(savedSession);
    }

    public TableSessionResponse.Detail getSessionById(UUID tenantId, UUID id) {
        log.info("Fetching table session by id: {} for tenantId: {}", id, tenantId);
        TableSession session = tableSessionRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND,
                    "Table session not found with id: " + id + " for tenant: " + tenantId
                ));
        return tableSessionMapper.toDetail(session);
    }
}
