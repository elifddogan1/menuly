package com.menuly.api.catalog.service;

import com.menuly.api.catalog.entity.ProductOption;
import com.menuly.api.catalog.entity.ProductOptionValue;
import com.menuly.api.catalog.mapper.ProductOptionValueMapper;
import com.menuly.api.catalog.repository.ProductOptionRepository;
import com.menuly.api.catalog.repository.ProductOptionValueRepository;
import com.menuly.api.catalog.v1.dto.ProductOptionValueRequest;
import com.menuly.api.catalog.v1.dto.ProductOptionValueResponse;
import com.menuly.api.tenant.repository.TenantRepository;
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
public class ProductOptionValueService {

    private final ProductOptionValueRepository productOptionValueRepository;
    private final ProductOptionRepository productOptionRepository;
    private final TenantRepository tenantRepository;
    private final ProductOptionValueMapper productOptionValueMapper;

    @Transactional
    public ProductOptionValueResponse.Detail createOptionValue(UUID tenantId, ProductOptionValueRequest.Create request) {
        log.info("Creating option value for tenantId: {}, name: {}", tenantId, request.getName());

        if (!tenantRepository.existsById(tenantId)) {
            throw new RuntimeException("Tenant not found with id: " + tenantId);
        }

        ProductOption option = productOptionRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getOptionId(), tenantId)
                .orElseThrow(() -> new RuntimeException("Product option not found with id: " + request.getOptionId() + " for tenant: " + tenantId));

        ProductOptionValue value = productOptionValueMapper.toEntity(tenantId, option, request);
        ProductOptionValue savedValue = productOptionValueRepository.save(value);
        return productOptionValueMapper.toDetail(savedValue);
    }

    public ProductOptionValueResponse.Detail getOptionValueById(UUID tenantId, UUID id) {
        log.info("Fetching option value by id: {} for tenantId: {}", id, tenantId);
        ProductOptionValue value = productOptionValueRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product option value not found with id: " + id + " for tenant: " + tenantId));
        return productOptionValueMapper.toDetail(value);
    }

    public List<ProductOptionValueResponse.Detail> getOptionValuesByOptionId(UUID tenantId, UUID optionId) {
        log.info("Fetching option values for optionId: {} and tenantId: {}", optionId, tenantId);

        if (!productOptionRepository.findByIdAndTenantIdAndIsDeletedFalse(optionId, tenantId).isPresent()) {
            throw new RuntimeException("Product option not found with id: " + optionId + " for tenant: " + tenantId);
        }

        return productOptionValueRepository.findByOptionIdAndTenantIdAndIsDeletedFalse(optionId, tenantId).stream()
                .map(productOptionValueMapper::toDetail)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProductOptionValueResponse.Detail updateOptionValue(UUID tenantId, UUID id, ProductOptionValueRequest.Update request) {
        log.info("Updating option value with id: {} for tenantId: {}", id, tenantId);

        ProductOptionValue value = productOptionValueRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product option value not found with id: " + id + " for tenant: " + tenantId));

        value.setName(request.getName());
        value.setAdditionalPrice(request.getAdditionalPrice());

        ProductOptionValue updatedValue = productOptionValueRepository.save(value);
        return productOptionValueMapper.toDetail(updatedValue);
    }

    @Transactional
    public void deleteOptionValue(UUID tenantId, UUID id) {
        log.info("Soft deleting option value with id: {} for tenantId: {}", id, tenantId);

        ProductOptionValue value = productOptionValueRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product option value not found with id: " + id + " for tenant: " + tenantId));

        value.setDeleted(true);
        productOptionValueRepository.save(value);
    }
}
