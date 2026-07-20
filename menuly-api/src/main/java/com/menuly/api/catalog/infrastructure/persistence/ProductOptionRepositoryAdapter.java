package com.menuly.api.catalog.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.menuly.api.catalog.domain.model.ProductOption;
import com.menuly.api.catalog.domain.repository.ProductOptionRepository;
import com.menuly.api.catalog.infrastructure.persistence.entity.ProductJpaEntity;
import com.menuly.api.catalog.infrastructure.persistence.entity.ProductOptionJpaEntity;
import com.menuly.api.catalog.infrastructure.persistence.repository.SpringDataProductOptionRepository;
import com.menuly.api.catalog.infrastructure.persistence.repository.SpringDataProductRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ProductOptionRepositoryAdapter implements ProductOptionRepository {

    private final SpringDataProductOptionRepository springDataRepository;
    private final SpringDataProductRepository productRepository;

    @Override
    public ProductOption save(ProductOption option) {
        ProductOptionJpaEntity entity = springDataRepository.findById(option.getId())
                .orElseGet(() -> {
                    ProductJpaEntity product = productRepository.findById(option.getProductId())
                            .orElseThrow(() -> new RuntimeException("Product not found with id: " + option.getProductId()));
                    return ProductOptionJpaEntity.builder()
                            .product(product)
                            .build();
                });

        entity.setId(option.getId());
        entity.setTenantId(option.getTenantId());
        entity.setTitle(option.getTitle());
        entity.setType(option.getType());
        entity.setRequired(option.isRequired());
        entity.setDeleted(option.isDeleted());

        ProductOptionJpaEntity saved = springDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<ProductOption> findByIdAndTenantId(UUID id, UUID tenantId) {
        return springDataRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .map(this::toDomain);
    }

    @Override
    public List<ProductOption> findByProductIdAndTenantId(UUID productId, UUID tenantId) {
        return springDataRepository.findByProductIdAndTenantIdAndIsDeletedFalse(productId, tenantId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private ProductOption toDomain(ProductOptionJpaEntity entity) {
        if (entity == null) {
            return null;
        }
        return new ProductOption(
                entity.getId(),
                entity.getTenantId(),
                entity.getProduct().getId(),
                entity.getTitle(),
                entity.getType(),
                entity.isRequired(),
                entity.isDeleted()
        );
    }
}
