package com.menuly.api.catalog.service;

import com.menuly.api.catalog.entity.Product;
import com.menuly.api.catalog.entity.ProductOption;
import com.menuly.api.catalog.entity.ProductOptionValue;
import com.menuly.api.catalog.mapper.ProductOptionMapper;
import com.menuly.api.catalog.mapper.ProductOptionValueMapper;
import com.menuly.api.catalog.repository.ProductOptionRepository;
import com.menuly.api.catalog.repository.ProductOptionValueRepository;
import com.menuly.api.catalog.repository.ProductRepository;
import com.menuly.api.catalog.v1.dto.ProductOptionRequest;
import com.menuly.api.catalog.v1.dto.ProductOptionResponse;
import com.menuly.api.catalog.v1.dto.ProductOptionValueResponse;
import com.menuly.api.security.TenantContextHolder;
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
public class ProductOptionService {

    private final ProductOptionRepository productOptionRepository;
    private final ProductOptionValueRepository productOptionValueRepository;
    private final ProductRepository productRepository;
    private final TenantRepository tenantRepository;
    private final ProductOptionMapper productOptionMapper;
    private final ProductOptionValueMapper productOptionValueMapper;

    // ==========================================
    // TENANT ADMIN OPERATIONS (Uses Context)
    // ==========================================

    @Transactional
    public ProductOptionResponse.Detail createOption(ProductOptionRequest.Create request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Creating option for tenantId (from context): {}, title: {}", tenantId, request.getTitle());

        if (!tenantRepository.existsById(tenantId)) {
            throw new RuntimeException("Tenant not found with id: " + tenantId);
        }

        Product product = productRepository.findByIdAndTenantIdAndIsDeletedFalse(request.getProductId(), tenantId)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + request.getProductId() + " for tenant: " + tenantId));

        ProductOption option = productOptionMapper.toEntity(tenantId, product, request);
        ProductOption savedOption = productOptionRepository.save(option);
        return productOptionMapper.toDetail(savedOption);
    }

    public ProductOptionResponse.Detail getOptionByIdForTenant(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        return getOptionByIdForPublic(tenantId, id);
    }

    public List<ProductOptionResponse.Detail> getOptionsByProductIdForTenant(UUID productId) {
        UUID tenantId = TenantContextHolder.getTenantId();
        return getOptionsByProductIdForPublic(tenantId, productId);
    }

    @Transactional
    public ProductOptionResponse.Detail updateOption(UUID id, ProductOptionRequest.Update request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Updating option with id: {} for tenantId (from context): {}", id, tenantId);

        ProductOption option = productOptionRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product option not found with id: " + id + " for tenant: " + tenantId));

        option.setTitle(request.getTitle());
        option.setType(request.getType());
        option.setRequired(request.getIsRequired());

        ProductOption updatedOption = productOptionRepository.save(option);
        
        List<ProductOptionValue> values = productOptionValueRepository.findByOptionIdAndTenantIdAndIsDeletedFalse(id, tenantId);
        List<ProductOptionValueResponse.Detail> valueDetails = values.stream()
                .map(productOptionValueMapper::toDetail)
                .collect(Collectors.toList());

        return productOptionMapper.toDetail(updatedOption, valueDetails);
    }

    @Transactional
    public void deleteOption(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Soft deleting option with id: {} for tenantId (from context): {}", id, tenantId);

        ProductOption option = productOptionRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product option not found with id: " + id + " for tenant: " + tenantId));

        option.setDeleted(true);
        productOptionRepository.save(option);
    }

    // ==========================================
    // PUBLIC OPERATIONS (Uses Path Param)
    // ==========================================

    public ProductOptionResponse.Detail getOptionByIdForPublic(UUID tenantId, UUID id) {
        log.info("Public: Fetching option by id: {} for tenantId: {}", id, tenantId);
        ProductOption option = productOptionRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Product option not found with id: " + id + " for tenant: " + tenantId));

        List<ProductOptionValue> values = productOptionValueRepository.findByOptionIdAndTenantIdAndIsDeletedFalse(id, tenantId);
        List<ProductOptionValueResponse.Detail> valueDetails = values.stream()
                .map(productOptionValueMapper::toDetail)
                .collect(Collectors.toList());

        return productOptionMapper.toDetail(option, valueDetails);
    }

    public List<ProductOptionResponse.Detail> getOptionsByProductIdForPublic(UUID tenantId, UUID productId) {
        log.info("Public: Fetching options for productId: {} and tenantId: {}", productId, tenantId);
        
        if (!productRepository.findByIdAndTenantIdAndIsDeletedFalse(productId, tenantId).isPresent()) {
            throw new RuntimeException("Product not found with id: " + productId + " for tenant: " + tenantId);
        }

        List<ProductOption> options = productOptionRepository.findByProductIdAndTenantIdAndIsDeletedFalse(productId, tenantId);
        return options.stream()
                .map(option -> {
                    List<ProductOptionValue> values = productOptionValueRepository.findByOptionIdAndTenantIdAndIsDeletedFalse(option.getId(), tenantId);
                    List<ProductOptionValueResponse.Detail> valueDetails = values.stream()
                            .map(productOptionValueMapper::toDetail)
                            .collect(Collectors.toList());
                    return productOptionMapper.toDetail(option, valueDetails);
                })
                .collect(Collectors.toList());
    }
}
