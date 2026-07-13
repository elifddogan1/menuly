package com.menuly.api.tenant.service;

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
    public TableResponse.Detail createTable(UUID tenantId, TableRequest.Create request) {
        log.info("Creating table for tenantId: {}, tableNo: {}", tenantId, request.getTableNo());
        
        if (!tenantRepository.existsById(tenantId)) {
            throw new RuntimeException("Tenant not found with id: " + tenantId);
        }

        Table table = tableMapper.toEntity(tenantId, request);
        Table savedTable = tableRepository.save(table);
        return tableMapper.toDetail(savedTable);
    }

    public TableResponse.Detail getTableById(UUID tenantId, UUID id) {
        log.info("Fetching table by id: {} for tenantId: {}", id, tenantId);
        Table table = tableRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Table not found with id: " + id + " for tenant: " + tenantId));
        return tableMapper.toDetail(table);
    }

    public List<TableResponse.Detail> getTablesByTenant(UUID tenantId) {
        log.info("Fetching all active tables for tenantId: {}", tenantId);
        return tableRepository.findByTenantIdAndIsDeletedFalse(tenantId).stream()
                .map(tableMapper::toDetail)
                .collect(Collectors.toList());
    }

    @Transactional
    public TableResponse.Detail updateTable(UUID tenantId, UUID id, TableRequest.Update request) {
        log.info("Updating table with id: {} for tenantId: {}", id, tenantId);
        
        Table table = tableRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Table not found with id: " + id + " for tenant: " + tenantId));

        table.setTableNo(request.getTableNo());
        table.setQrHash(request.getQrHash());

        Table updatedTable = tableRepository.save(table);
        return tableMapper.toDetail(updatedTable);
    }

    @Transactional
    public void deleteTable(UUID tenantId, UUID id) {
        log.info("Soft deleting table with id: {} for tenantId: {}", id, tenantId);
        
        Table table = tableRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Table not found with id: " + id + " for tenant: " + tenantId));

        table.setDeleted(true);
        tableRepository.save(table);
    }
}
