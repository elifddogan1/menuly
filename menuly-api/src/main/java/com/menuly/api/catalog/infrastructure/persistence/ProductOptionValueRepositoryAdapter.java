package com.menuly.api.catalog.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.menuly.api.catalog.domain.model.ProductOptionValue;
import com.menuly.api.catalog.domain.repository.ProductOptionValueRepository;
import com.menuly.api.catalog.infrastructure.persistence.entity.ProductOptionJpaEntity;
import com.menuly.api.catalog.infrastructure.persistence.entity.ProductOptionValueJpaEntity;
import com.menuly.api.catalog.infrastructure.persistence.repository.SpringDataProductOptionRepository;
import com.menuly.api.catalog.infrastructure.persistence.repository.SpringDataProductOptionValueRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProductOptionValueRepositoryAdapter implements ProductOptionValueRepository {

    private final SpringDataProductOptionValueRepository springDataRepository;
    private final SpringDataProductOptionRepository optionRepository;

    @Override
    public ProductOptionValue save(ProductOptionValue value) {
        ProductOptionValueJpaEntity entity = springDataRepository.findById(value.getId())
                .orElseGet(() -> {
                    ProductOptionJpaEntity option = optionRepository.findById(value.getOptionId())
                            .orElseThrow(() -> new RuntimeException("Product option not found with id: " + value.getOptionId()));
                    return ProductOptionValueJpaEntity.builder()
                            .option(option)
                            .build();
                });

        entity.setId(value.getId());
        entity.setTenantId(value.getTenantId());
        entity.setName(value.getName());
        entity.setAdditionalPrice(value.getAdditionalPrice());
        entity.setDeleted(value.isDeleted());

        ProductOptionValueJpaEntity saved = springDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<ProductOptionValue> findByIdAndTenantId(UUID id, UUID tenantId) {
        return springDataRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .map(this::toDomain);
    }

    @Override
    public List<ProductOptionValue> findByOptionIdAndTenantId(UUID optionId, UUID tenantId) {
        return springDataRepository.findByOptionIdAndTenantIdAndIsDeletedFalse(optionId, tenantId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private ProductOptionValue toDomain(ProductOptionValueJpaEntity entity) {
        if (entity == null) {
            return null;
        }
        return new ProductOptionValue(
                entity.getId(),
                entity.getTenantId(),
                entity.getOption().getId(),
                entity.getName(),
                entity.getAdditionalPrice(),
                entity.isDeleted()
        );
    }
}
