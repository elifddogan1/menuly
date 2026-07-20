package com.menuly.api.catalog.v1.controller;

import com.menuly.api.catalog.service.CategoryService;
import com.menuly.api.catalog.v1.dto.CategoryRequest;
import com.menuly.api.catalog.v1.dto.CategoryResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenant/categories")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TENANT')")
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<CategoryResponse.Detail> createCategory(
            @Valid @RequestBody CategoryRequest.Create request) {
        CategoryResponse.Detail detail = categoryService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse.Detail> getCategoryById(
            @PathVariable UUID id) {
        CategoryResponse.Detail detail = categoryService.getCategoryByIdForTenant(id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse.Detail>> getCategories(
            @ModelAttribute CategoryRequest.Search search) {
        List<CategoryResponse.Detail> details = categoryService.getCategoriesForTenant(search);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse.Detail> updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody CategoryRequest.Update request) {
        CategoryResponse.Detail detail = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable UUID id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
