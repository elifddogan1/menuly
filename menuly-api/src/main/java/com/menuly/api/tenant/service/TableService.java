package com.menuly.api.tenant.service;

import com.menuly.api.security.TenantContextHolder;
import com.menuly.api.tenant.entity.Table;
import com.menuly.api.tenant.mapper.TableMapper;
import com.menuly.api.tenant.repository.TableRepository;
import com.menuly.api.tenant.repository.TenantRepository;
import com.menuly.api.tenant.v1.dto.TableRequest;
import com.menuly.api.tenant.v1.dto.TableResponse;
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
public class TableService {

    private final TableRepository tableRepository;
    private final TenantRepository tenantRepository;
    private final TableMapper tableMapper;

    @Transactional
    public TableResponse.Detail createTable(TableRequest.Create request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Creating table for tenantId (from context): {}, tableNo: {}", tenantId, request.getTableNo());
        
        if (!tenantRepository.existsById(tenantId)) {
            throw new RuntimeException("Tenant not found with id: " + tenantId);
        }

        Table table = tableMapper.toEntity(tenantId, request);
        Table savedTable = tableRepository.save(table);
        return tableMapper.toDetail(savedTable);
    }

    public TableResponse.Detail getTableById(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Fetching table by id: {} for tenantId (from context): {}", id, tenantId);
        Table table = tableRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Table not found with id: " + id + " for tenant: " + tenantId));
        return tableMapper.toDetail(table);
    }

    public List<TableResponse.Detail> getTablesByTenant() {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Fetching all active tables for tenantId (from context): {}", tenantId);
        return tableRepository.findByTenantIdAndIsDeletedFalse(tenantId).stream()
                .map(tableMapper::toDetail)
                .collect(Collectors.toList());
    }

    @Transactional
    public TableResponse.Detail updateTable(UUID id, TableRequest.Update request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Updating table with id: {} for tenantId (from context): {}", id, tenantId);
        
        Table table = tableRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Table not found with id: " + id + " for tenant: " + tenantId));

        table.setTableNo(request.getTableNo());

        Table updatedTable = tableRepository.save(table);
        return tableMapper.toDetail(updatedTable);
    }

    @Transactional
    public void deleteTable(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Soft deleting table with id: {} for tenantId (from context): {}", id, tenantId);
        
        Table table = tableRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Table not found with id: " + id + " for tenant: " + tenantId));

        table.setDeleted(true);
        tableRepository.save(table);
    }

    public TableResponse.Detail getTableByQrHash(UUID tenantId, String qrHash) {
        log.info("Fetching table by qrHash: {} for tenantId: {}", qrHash, tenantId);
        Table table = tableRepository.findByTenantIdAndQrHashAndIsDeletedFalse(tenantId, qrHash)
                .orElseThrow(() -> new RuntimeException("Table not found with hash: " + qrHash));
        return tableMapper.toDetail(table);
    }
}
