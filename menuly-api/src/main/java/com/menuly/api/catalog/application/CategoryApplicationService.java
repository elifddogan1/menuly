package com.menuly.api.catalog.application;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.menuly.api.catalog.domain.event.CategoryDeletedEvent;
import com.menuly.api.catalog.domain.model.Category;
import com.menuly.api.catalog.domain.repository.CategoryRepository;
import com.menuly.api.catalog.mapper.CategoryMapper;
import com.menuly.api.catalog.v1.dto.CategoryRequest;
import com.menuly.api.catalog.v1.dto.CategoryResponse;
import com.menuly.api.security.TenantContextHolder;
import com.menuly.api.tenant.repository.TenantRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryApplicationService {

    private final CategoryRepository categoryRepository; // Domain Interface
    private final TenantRepository tenantRepository;
    private final CategoryMapper categoryMapper;
    private final ApplicationEventPublisher eventPublisher;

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

        // Domain Model Yaratılıyor (İş Kuralı Çalışır)
        Category category = new Category(tenantId, request.getName(), request.getDisplayOrder());
        
        Category savedCategory = categoryRepository.save(category);
        return categoryMapper.toDetail(savedCategory);
    }

    public CategoryResponse.Detail getCategoryByIdForTenant(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Fetching category by id: {} for tenantId (from context): {}", id, tenantId);
        
        Category category = categoryRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id + " for tenant: " + tenantId));
        return categoryMapper.toDetail(category);
    }

    public List<CategoryResponse.Detail> getCategoriesForTenant(CategoryRequest.Search search) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Fetching categories for tenantId (from context): {} with search criteria", tenantId);
        
        return getCategoriesInternal(tenantId, search);
    }

    @Transactional
    public CategoryResponse.Detail updateCategory(UUID id, CategoryRequest.Update request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        log.info("Updating category with id: {} for tenantId (from context): {}", id, tenantId);

        Category category = categoryRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id + " for tenant: " + tenantId));

        // İş davranışı çağrılıyor (Setter yığını yerine)
        category.updateDetails(request.getName(), request.getDisplayOrder());

        Category updatedCategory = categoryRepository.save(category);
        return categoryMapper.toDetail(updatedCategory);
    }

    @Transactional
    public void deleteCategory(UUID id) {
        UUID tenantId = TenantContextHolder.getTenantId();
        
        Category category = categoryRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));

        // Soft delete işlemini gerçekleştiriyoruz
        category.markAsDeleted();
        categoryRepository.save(category);

        log.info("Category marked as deleted: {}, Tenant: {}", id, tenantId);

        // 2. RADYO YAYINI: Olayı fırlatıyoruz!
        eventPublisher.publishEvent(new CategoryDeletedEvent(id, tenantId));
    }

    // ==========================================
    // PUBLIC OPERATIONS (Uses Path Param)
    // ==========================================

    public CategoryResponse.Detail getCategoryByIdForPublic(UUID tenantId, UUID id) {
        log.info("Public: Fetching category by id: {} for tenantId: {}", id, tenantId);
        Category category = categoryRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id + " for tenant: " + tenantId));
        return categoryMapper.toDetail(category);
    }

    public List<CategoryResponse.Detail> getCategoriesForPublic(UUID tenantId, CategoryRequest.Search search) {
        log.info("Public: Fetching categories for tenantId: {}", tenantId);
        return getCategoriesInternal(tenantId, search);
    }

    // Ortak Arama Yardımcı Metodu
    private List<CategoryResponse.Detail> getCategoriesInternal(UUID tenantId, CategoryRequest.Search search) {
        List<Category> categories;
        if (search != null && StringUtils.hasText(search.getName())) {
            categories = categoryRepository.searchByTenantIdAndName(tenantId, search.getName());
        } else {
            categories = categoryRepository.findByTenantIdOrdered(tenantId);
        }
        return categories.stream()
                .map(categoryMapper::toDetail)
                .collect(Collectors.toList());
    }
}