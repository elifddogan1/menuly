package com.menuly.api.catalog.v1.controller;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.menuly.api.catalog.application.ProductOptionApplicationService;
import com.menuly.api.catalog.v1.dto.ProductOptionRequest;
import com.menuly.api.catalog.v1.dto.ProductOptionResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/tenant/product-options")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TENANT')")
public class ProductOptionController {

    private final ProductOptionApplicationService productOptionService;

    @PostMapping
    public ResponseEntity<ProductOptionResponse.Detail> createOption(
            @Valid @RequestBody ProductOptionRequest.Create request) {
        ProductOptionResponse.Detail detail = productOptionService.createOption(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductOptionResponse.Detail> getOptionById(
            @PathVariable UUID id) {
        ProductOptionResponse.Detail detail = productOptionService.getOptionByIdForTenant(id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ProductOptionResponse.Detail>> getOptionsByProductId(
            @PathVariable UUID productId) {
        List<ProductOptionResponse.Detail> details = productOptionService.getOptionsByProductIdForTenant(productId);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductOptionResponse.Detail> updateOption(
            @PathVariable UUID id,
            @Valid @RequestBody ProductOptionRequest.Update request) {
        ProductOptionResponse.Detail detail = productOptionService.updateOption(id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOption(
            @PathVariable UUID id) {
        productOptionService.deleteOption(id);
        return ResponseEntity.noContent().build();
    }
}
