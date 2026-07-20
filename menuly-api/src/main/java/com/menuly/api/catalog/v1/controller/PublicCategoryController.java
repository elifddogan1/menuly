package com.menuly.api.catalog.v1.controller;

import com.menuly.api.catalog.service.CategoryService;
import com.menuly.api.catalog.v1.dto.CategoryResponse;
import com.menuly.api.catalog.v1.dto.CategoryRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/public/tenants/{tenantId}/categories")
@RequiredArgsConstructor
public class PublicCategoryController {

    private final CategoryService categoryService;

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse.Detail> getCategoryById(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        CategoryResponse.Detail detail = categoryService.getCategoryByIdForPublic(tenantId, id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse.Detail>> getCategories(
            @PathVariable UUID tenantId,
            @ModelAttribute CategoryRequest.Search search) {
        List<CategoryResponse.Detail> details = categoryService.getCategoriesForPublic(tenantId, search);
        return ResponseEntity.ok(details);
    }
}
