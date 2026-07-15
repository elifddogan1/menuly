package com.menuly.api.catalog.service;

import com.menuly.api.catalog.entity.Category;
import com.menuly.api.catalog.mapper.CategoryMapper;
import com.menuly.api.catalog.repository.CategoryRepository;
import com.menuly.api.catalog.v1.dto.CategoryRequest;
import com.menuly.api.catalog.v1.dto.CategoryResponse;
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
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TenantRepository tenantRepository;
    private final CategoryMapper categoryMapper;

    // ==========================================
    // TENANT ADMIN OPERATIONS (Uses Context)
    // ==========================================

    @Transactional
    public CategoryResponse.Detail createCategory(CategoryRequest.Create request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Creating category for tenantId (from context): {}, name: {}", tenantId, request.getName());
        
        if (!tenantRepository.existsById(tenantId)) {
            throw new RuntimeException("Tenant not found with id: " + tenantId);
        }

        Category category = categoryMapper.toEntity(tenantId, request);
        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.toDetail(savedCategory);
    }

    public CategoryResponse.Detail getCategoryByIdForTenant(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Fetching category by id: {} for tenantId (from context): {}", id, tenantId);
        Category category = categoryRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id + " for tenant: " + tenantId));
        return categoryMapper.toDetail(category);
    }

    public List<CategoryResponse.Detail> getCategoriesForTenant(CategoryRequest.Search search) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Fetching categories for tenantId (from context): {} with search criteria", tenantId);
        List<Category> categories;
        if (search != null && org.springframework.util.StringUtils.hasText(search.getName())) {
            categories = categoryRepository.searchCategories(tenantId, search.getName());
        } else {
            categories = categoryRepository.findByTenantIdAndIsDeletedFalseOrderByDisplayOrderAsc(tenantId);
        }
        return categories.stream()
                .map(categoryMapper::toDetail)
                .collect(Collectors.toList());
    }

    @Transactional
    public CategoryResponse.Detail updateCategory(UUID id, CategoryRequest.Update request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Updating category with id: {} for tenantId (from context): {}", id, tenantId);
        
        Category category = categoryRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id + " for tenant: " + tenantId));

        category.setName(request.getName());
        category.setDisplayOrder(request.getDisplayOrder());

        Category updatedCategory = categoryRepository.save(category);
        return categoryMapper.toDetail(updatedCategory);
    }

    @Transactional
    public void deleteCategory(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Soft deleting category with id: {} for tenantId (from context): {}", id, tenantId);
        
        Category category = categoryRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id + " for tenant: " + tenantId));

        category.setDeleted(true);
        categoryRepository.save(category);
    }

    // ==========================================
    // PUBLIC OPERATIONS (Uses Path Param)
    // ==========================================

    public CategoryResponse.Detail getCategoryByIdForPublic(UUID tenantId, UUID id) {
        log.info("Public: Fetching category by id: {} for tenantId: {}", id, tenantId);
        Category category = categoryRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id + " for tenant: " + tenantId));
        return categoryMapper.toDetail(category);
    }

    public List<CategoryResponse.Detail> getCategoriesForPublic(UUID tenantId, CategoryRequest.Search search) {
        log.info("Public: Fetching categories for tenantId: {}", tenantId);
        List<Category> categories;
        if (search != null && org.springframework.util.StringUtils.hasText(search.getName())) {
            categories = categoryRepository.searchCategories(tenantId, search.getName());
        } else {
            categories = categoryRepository.findByTenantIdAndIsDeletedFalseOrderByDisplayOrderAsc(tenantId);
        }
        return categories.stream()
                .map(categoryMapper::toDetail)
                .collect(Collectors.toList());
    }
}
