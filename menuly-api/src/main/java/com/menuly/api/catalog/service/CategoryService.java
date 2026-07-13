package com.menuly.api.catalog.service;

import com.menuly.api.catalog.entity.Category;
import com.menuly.api.catalog.mapper.CategoryMapper;
import com.menuly.api.catalog.repository.CategoryRepository;
import com.menuly.api.catalog.v1.dto.CategoryRequest;
import com.menuly.api.catalog.v1.dto.CategoryResponse;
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
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TenantRepository tenantRepository;
    private final CategoryMapper categoryMapper;

    @Transactional
    public CategoryResponse.Detail createCategory(UUID tenantId, CategoryRequest.Create request) {
        log.info("Creating category for tenantId: {}, name: {}", tenantId, request.getName());
        
        if (!tenantRepository.existsById(tenantId)) {
            throw new RuntimeException("Tenant not found with id: " + tenantId);
        }

        Category category = categoryMapper.toEntity(tenantId, request);
        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.toDetail(savedCategory);
    }

    public CategoryResponse.Detail getCategoryById(UUID tenantId, UUID id) {
        log.info("Fetching category by id: {} for tenantId: {}", id, tenantId);
        Category category = categoryRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id + " for tenant: " + tenantId));
        return categoryMapper.toDetail(category);
    }

    public List<CategoryResponse.Detail> getCategories(UUID tenantId, CategoryRequest.Search search) {
        log.info("Fetching categories for tenantId: {} with search criteria", tenantId);
        List<Category> categories;
        if (search != null) {
            categories = categoryRepository.searchCategories(tenantId, search.getName());
        } else {
            categories = categoryRepository.findByTenantIdAndIsDeletedFalseOrderByDisplayOrderAsc(tenantId);
        }
        return categories.stream()
                .map(categoryMapper::toDetail)
                .collect(Collectors.toList());
    }

    @Transactional
    public CategoryResponse.Detail updateCategory(UUID tenantId, UUID id, CategoryRequest.Update request) {
        log.info("Updating category with id: {} for tenantId: {}", id, tenantId);
        
        Category category = categoryRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id + " for tenant: " + tenantId));

        category.setName(request.getName());
        category.setDisplayOrder(request.getDisplayOrder());

        Category updatedCategory = categoryRepository.save(category);
        return categoryMapper.toDetail(updatedCategory);
    }

    @Transactional
    public void deleteCategory(UUID tenantId, UUID id) {
        log.info("Soft deleting category with id: {} for tenantId: {}", id, tenantId);
        
        Category category = categoryRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id + " for tenant: " + tenantId));

        category.setDeleted(true);
        categoryRepository.save(category);
    }
}
