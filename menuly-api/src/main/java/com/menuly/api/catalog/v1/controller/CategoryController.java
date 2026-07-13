package com.menuly.api.catalog.v1.controller;

import com.menuly.api.catalog.service.CategoryService;
import com.menuly.api.catalog.v1.dto.CategoryRequest;
import com.menuly.api.catalog.v1.dto.CategoryResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<CategoryResponse.Detail> createCategory(
            @PathVariable UUID tenantId,
            @Valid @RequestBody CategoryRequest.Create request) {
        CategoryResponse.Detail detail = categoryService.createCategory(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse.Detail> getCategoryById(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        CategoryResponse.Detail detail = categoryService.getCategoryById(tenantId, id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse.Detail>> getCategories(
            @PathVariable UUID tenantId,
            @ModelAttribute CategoryRequest.Search search) {
        List<CategoryResponse.Detail> details = categoryService.getCategories(tenantId, search);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse.Detail> updateCategory(
            @PathVariable UUID tenantId,
            @PathVariable UUID id,
            @Valid @RequestBody CategoryRequest.Update request) {
        CategoryResponse.Detail detail = categoryService.updateCategory(tenantId, id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        categoryService.deleteCategory(tenantId, id);
        return ResponseEntity.noContent().build();
    }
}
