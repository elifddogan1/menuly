package com.menuly.api.catalog.v1.controller;

import com.menuly.api.catalog.service.ProductOptionService;
import com.menuly.api.catalog.v1.dto.ProductOptionRequest;
import com.menuly.api.catalog.v1.dto.ProductOptionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/product-options")
@RequiredArgsConstructor
public class ProductOptionController {

    private final ProductOptionService productOptionService;

    @PostMapping
    public ResponseEntity<ProductOptionResponse.Detail> createOption(
            @PathVariable UUID tenantId,
            @Valid @RequestBody ProductOptionRequest.Create request) {
        ProductOptionResponse.Detail detail = productOptionService.createOption(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductOptionResponse.Detail> getOptionById(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        ProductOptionResponse.Detail detail = productOptionService.getOptionById(tenantId, id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ProductOptionResponse.Detail>> getOptionsByProductId(
            @PathVariable UUID tenantId,
            @PathVariable UUID productId) {
        List<ProductOptionResponse.Detail> details = productOptionService.getOptionsByProductId(tenantId, productId);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductOptionResponse.Detail> updateOption(
            @PathVariable UUID tenantId,
            @PathVariable UUID id,
            @Valid @RequestBody ProductOptionRequest.Update request) {
        ProductOptionResponse.Detail detail = productOptionService.updateOption(tenantId, id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOption(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        productOptionService.deleteOption(tenantId, id);
        return ResponseEntity.noContent().build();
    }
}
