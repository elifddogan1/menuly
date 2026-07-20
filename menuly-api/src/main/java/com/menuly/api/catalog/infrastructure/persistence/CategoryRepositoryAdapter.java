package com.menuly.api.catalog.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.menuly.api.catalog.domain.model.Category;
import com.menuly.api.catalog.domain.repository.CategoryRepository;
import com.menuly.api.catalog.infrastructure.persistence.entity.CategoryJpaEntity;
import com.menuly.api.catalog.infrastructure.persistence.repository.SpringDataCategoryRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CategoryRepositoryAdapter implements CategoryRepository {

    private final SpringDataCategoryRepository springDataRepository;

    @Override
    public Category save(Category category) {
        CategoryJpaEntity entity = springDataRepository.findById(category.getId())
                .orElseGet(() -> CategoryJpaEntity.builder()
                        .name(category.getName())
                        .displayOrder(category.getDisplayOrder())
                        .build());

        entity.setId(category.getId());
        entity.setTenantId(category.getTenantId());
        entity.setName(category.getName());
        entity.setDisplayOrder(category.getDisplayOrder());
        entity.setDeleted(category.isDeleted());

        CategoryJpaEntity saved = springDataRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<Category> findByIdAndTenantId(UUID id, UUID tenantId) {
        return springDataRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .map(this::toDomain);
    }

    @Override
    public List<Category> findByTenantIdOrdered(UUID tenantId) {
        return springDataRepository.findByTenantIdAndIsDeletedFalseOrderByDisplayOrderAsc(tenantId)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Category> searchByTenantIdAndName(UUID tenantId, String name) {
        return springDataRepository.searchCategories(tenantId, name)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    private Category toDomain(CategoryJpaEntity entity) {
        return new Category(
                entity.getId(),
                entity.getTenantId(),
                entity.getName(),
                entity.getDisplayOrder(),
                entity.isDeleted()
        );
    }
}