package com.menuly.api.catalog.v1.controller;

import java.util.List; // YENİ SERVİS İMPORT EDİLDİ
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.menuly.api.catalog.application.CategoryApplicationService;
import com.menuly.api.catalog.v1.dto.CategoryRequest;
import com.menuly.api.catalog.v1.dto.CategoryResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/public/tenants/{tenantId}/categories")
@RequiredArgsConstructor
public class PublicCategoryController {

    // Eski CategoryService yerine YENİ ApplicationService enjekte edildi
    private final CategoryApplicationService categoryApplicationService;

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse.Detail> getCategoryById(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        CategoryResponse.Detail detail = categoryApplicationService.getCategoryByIdForPublic(tenantId, id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse.Detail>> getCategories(
            @PathVariable UUID tenantId,
            @org.springdoc.core.annotations.ParameterObject CategoryRequest.Search search) {
        List<CategoryResponse.Detail> details = categoryApplicationService.getCategoriesForPublic(tenantId, search);
        return ResponseEntity.ok(details);
    }
}