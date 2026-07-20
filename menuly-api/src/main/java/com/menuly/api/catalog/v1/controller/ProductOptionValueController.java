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

import com.menuly.api.catalog.application.ProductOptionValueApplicationService;
import com.menuly.api.catalog.v1.dto.ProductOptionValueRequest;
import com.menuly.api.catalog.v1.dto.ProductOptionValueResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/tenant/product-option-values")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TENANT')")
public class ProductOptionValueController {

    private final ProductOptionValueApplicationService productOptionValueService;

    @PostMapping
    public ResponseEntity<ProductOptionValueResponse.Detail> createOptionValue(
            @Valid @RequestBody ProductOptionValueRequest.Create request) {
        ProductOptionValueResponse.Detail detail = productOptionValueService.createOptionValue(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductOptionValueResponse.Detail> getOptionValueById(
            @PathVariable UUID id) {
        ProductOptionValueResponse.Detail detail = productOptionValueService.getOptionValueByIdForTenant(id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping("/option/{optionId}")
    public ResponseEntity<List<ProductOptionValueResponse.Detail>> getOptionValuesByOptionId(
            @PathVariable UUID optionId) {
        List<ProductOptionValueResponse.Detail> details = productOptionValueService.getOptionValuesByOptionIdForTenant(optionId);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductOptionValueResponse.Detail> updateOptionValue(
            @PathVariable UUID id,
            @Valid @RequestBody ProductOptionValueRequest.Update request) {
        ProductOptionValueResponse.Detail detail = productOptionValueService.updateOptionValue(id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOptionValue(
            @PathVariable UUID id) {
        productOptionValueService.deleteOptionValue(id);
        return ResponseEntity.noContent().build();
    }
}
