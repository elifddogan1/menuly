package com.menuly.api.catalog.v1.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.menuly.api.catalog.application.CategoryApplicationService;
import com.menuly.api.catalog.v1.dto.CategoryRequest;
import com.menuly.api.catalog.v1.dto.CategoryResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/tenant/categories")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TENANT')")
public class CategoryController {

    private final CategoryApplicationService categoryApplicationService;

    @PostMapping
    public ResponseEntity<CategoryResponse.Detail> createCategory(
            @Valid @RequestBody CategoryRequest.Create request) {
        CategoryResponse.Detail detail = categoryApplicationService.createCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse.Detail> getCategoryById(
            @PathVariable UUID id) {
        CategoryResponse.Detail detail = categoryApplicationService.getCategoryByIdForTenant(id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponse.Detail>> getCategories(
            @org.springdoc.core.annotations.ParameterObject CategoryRequest.Search search) {
        List<CategoryResponse.Detail> details = categoryApplicationService.getCategoriesForTenant(search);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse.Detail> updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody CategoryRequest.Update request) {
        CategoryResponse.Detail detail = categoryApplicationService.updateCategory(id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable UUID id) {
        categoryApplicationService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
