package com.menuly.api.tenant.service;

import com.menuly.api.tenant.entity.Tenant;
import com.menuly.api.tenant.entity.enums.PaymentFlowType;
import com.menuly.api.tenant.mapper.TenantMapper;
import com.menuly.api.tenant.repository.TenantRepository;
import com.menuly.api.tenant.v1.dto.TenantRequest;
import com.menuly.api.tenant.v1.dto.TenantResponse;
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
public class TenantService {

    private final TenantRepository tenantRepository;
    private final TenantMapper tenantMapper;

    @Transactional
    public TenantResponse.Detail createTenant(TenantRequest.Create request) {
        log.info("Creating tenant with name: {} and slug: {}", request.getName(), request.getSlug());
        Tenant tenant = tenantMapper.toEntity(request);
        Tenant savedTenant = tenantRepository.save(tenant);
        return tenantMapper.toDetail(savedTenant);
    }

    public TenantResponse.Detail getTenantById(UUID id) {
        log.info("Fetching tenant by id: {}", id);
        Tenant tenant = tenantRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Tenant not found with id: " + id));
        return tenantMapper.toDetail(tenant);
    }

    public List<TenantResponse.Detail> getAllTenants() {
        log.info("Fetching all active tenants");
        return tenantRepository.findByIsDeletedFalse().stream()
                .map(tenantMapper::toDetail)
                .collect(Collectors.toList());
    }

    @Transactional
    public TenantResponse.Detail updateTenant(UUID id, TenantRequest.Update request) {
        log.info("Updating tenant with id: {}", id);
        
        Tenant tenant = tenantRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Tenant not found with id: " + id));

        tenant.setName(request.getName());
        tenant.setPaymentFlowType(request.getPaymentFlowType());
        tenant.setActive(request.getIsActive());

        Tenant updatedTenant = tenantRepository.save(tenant);
        return tenantMapper.toDetail(updatedTenant);
    }

    @Transactional
    public TenantResponse.Detail updateTenantSettings(UUID id, PaymentFlowType paymentFlowType) {
        log.info("Updating settings for tenant with id: {} to policy: {}", id, paymentFlowType);
        Tenant tenant = tenantRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Tenant not found with id: " + id));

        tenant.setPaymentFlowType(paymentFlowType);
        Tenant updatedTenant = tenantRepository.save(tenant);
        return tenantMapper.toDetail(updatedTenant);
    }

    @Transactional
    public void deleteTenant(UUID id) {
        log.info("Soft deleting tenant with id: {}", id);
        
        Tenant tenant = tenantRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new RuntimeException("Tenant not found with id: " + id));

        tenant.setDeleted(true);
        tenantRepository.save(tenant);
    }
}
