package com.menuly.api.catalog.application;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.menuly.api.catalog.domain.model.ProductOption;
import com.menuly.api.catalog.domain.model.ProductOptionValue;
import com.menuly.api.catalog.domain.repository.ProductOptionRepository;
import com.menuly.api.catalog.domain.repository.ProductOptionValueRepository;
import com.menuly.api.catalog.mapper.ProductOptionValueMapper;
import com.menuly.api.catalog.v1.dto.ProductOptionValueRequest;
import com.menuly.api.catalog.v1.dto.ProductOptionValueResponse;
import com.menuly.api.security.TenantContextHolder;
import com.menuly.api.tenant.repository.TenantRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductOptionValueApplicationService {

    private final ProductOptionValueRepository productOptionValueRepository;
    private final ProductOptionRepository productOptionRepository;
    private final TenantRepository tenantRepository;
    private final ProductOptionValueMapper productOptionValueMapper;

    // ==========================================
    // TENANT ADMIN OPERATIONS (Uses Context)
    // ==========================================

    @Transactional
    public ProductOptionValueResponse.Detail createOptionValue(ProductOptionValueRequest.Create request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Creating option value for tenantId (from context): {}, name: {}", tenantId, request.getName());

        if (!tenantRepository.existsById(tenantId)) {
            throw new RuntimeException("Tenant not found with id: " + tenantId);
        }

        ProductOption option = productOptionRepository.findByIdAndTenantId(request.getOptionId(), tenantId)
                .orElseThrow(() -> new RuntimeException("Product option not found with id: " + request.getOptionId() + " for tenant: " + tenantId));

        ProductOptionValue value = new ProductOptionValue(tenantId, option.getId(), request.getName(), request.getAdditionalPrice());
        ProductOptionValue savedValue = productOptionValueRepository.save(value);
        return productOptionValueMapper.toDetail(savedValue);
    }

    public ProductOptionValueResponse.Detail getOptionValueByIdForTenant(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        return getOptionValueByIdForPublic(tenantId, id);
    }

    public List<ProductOptionValueResponse.Detail> getOptionValuesByOptionIdForTenant(UUID optionId) {
        UUID tenantId = TenantContextHolder.getTenantId();
        return getOptionValuesByOptionIdForPublic(tenantId, optionId);
    }

    @Transactional
    public ProductOptionValueResponse.Detail updateOptionValue(UUID id, ProductOptionValueRequest.Update request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Updating option value with id: {} for tenantId (from context): {}", id, tenantId);

        ProductOptionValue value = productOptionValueRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product option value not found with id: " + id + " for tenant: " + tenantId));

        value.updateDetails(request.getName(), request.getAdditionalPrice());
        ProductOptionValue updatedValue = productOptionValueRepository.save(value);
        return productOptionValueMapper.toDetail(updatedValue);
    }

    @Transactional
    public void deleteOptionValue(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Soft deleting option value with id: {} for tenantId (from context): {}", id, tenantId);

        ProductOptionValue value = productOptionValueRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product option value not found with id: " + id + " for tenant: " + tenantId));

        value.markAsDeleted();
        productOptionValueRepository.save(value);
    }

    // ==========================================
    // PUBLIC OPERATIONS (Uses Path Param)
    // ==========================================

    public ProductOptionValueResponse.Detail getOptionValueByIdForPublic(UUID tenantId, UUID id) {
        log.info("Public: Fetching option value by id: {} for tenantId: {}", id, tenantId);
        ProductOptionValue value = productOptionValueRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product option value not found with id: " + id + " for tenant: " + tenantId));
        return productOptionValueMapper.toDetail(value);
    }

    public List<ProductOptionValueResponse.Detail> getOptionValuesByOptionIdForPublic(UUID tenantId, UUID optionId) {
        log.info("Public: Fetching option values for optionId: {} and tenantId: {}", optionId, tenantId);

        if (!productOptionRepository.findByIdAndTenantId(optionId, tenantId).isPresent()) {
            throw new RuntimeException("Product option not found with id: " + optionId + " for tenant: " + tenantId);
        }

        return productOptionValueRepository.findByOptionIdAndTenantId(optionId, tenantId).stream()
                .map(productOptionValueMapper::toDetail)
                .collect(Collectors.toList());
    }
}
