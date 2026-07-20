package com.menuly.api.catalog.v1.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.menuly.api.catalog.application.ProductOptionApplicationService;
import com.menuly.api.catalog.v1.dto.ProductOptionResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/public/tenants/{tenantId}/product-options")
@RequiredArgsConstructor
public class PublicProductOptionController {

    private final ProductOptionApplicationService productOptionService;

    @GetMapping("/{id}")
    public ResponseEntity<ProductOptionResponse.Detail> getOptionById(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        ProductOptionResponse.Detail detail = productOptionService.getOptionByIdForPublic(tenantId, id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<ProductOptionResponse.Detail>> getOptionsByProductId(
            @PathVariable UUID tenantId,
            @PathVariable UUID productId) {
        List<ProductOptionResponse.Detail> details = productOptionService.getOptionsByProductIdForPublic(tenantId, productId);
        return ResponseEntity.ok(details);
    }
}
