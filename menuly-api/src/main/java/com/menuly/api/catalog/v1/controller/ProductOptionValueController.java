package com.menuly.api.catalog.v1.controller;

import com.menuly.api.catalog.service.ProductOptionValueService;
import com.menuly.api.catalog.v1.dto.ProductOptionValueRequest;
import com.menuly.api.catalog.v1.dto.ProductOptionValueResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/product-option-values")
@RequiredArgsConstructor
public class ProductOptionValueController {

    private final ProductOptionValueService productOptionValueService;

    @PostMapping
    public ResponseEntity<ProductOptionValueResponse.Detail> createOptionValue(
            @PathVariable UUID tenantId,
            @Valid @RequestBody ProductOptionValueRequest.Create request) {
        ProductOptionValueResponse.Detail detail = productOptionValueService.createOptionValue(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductOptionValueResponse.Detail> getOptionValueById(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        ProductOptionValueResponse.Detail detail = productOptionValueService.getOptionValueById(tenantId, id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping("/option/{optionId}")
    public ResponseEntity<List<ProductOptionValueResponse.Detail>> getOptionValuesByOptionId(
            @PathVariable UUID tenantId,
            @PathVariable UUID optionId) {
        List<ProductOptionValueResponse.Detail> details = productOptionValueService.getOptionValuesByOptionId(tenantId, optionId);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductOptionValueResponse.Detail> updateOptionValue(
            @PathVariable UUID tenantId,
            @PathVariable UUID id,
            @Valid @RequestBody ProductOptionValueRequest.Update request) {
        ProductOptionValueResponse.Detail detail = productOptionValueService.updateOptionValue(tenantId, id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOptionValue(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        productOptionValueService.deleteOptionValue(tenantId, id);
        return ResponseEntity.noContent().build();
    }
}
