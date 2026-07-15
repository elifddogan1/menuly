package com.menuly.api.catalog.v1.controller;

import com.menuly.api.catalog.service.ProductOptionService;
import com.menuly.api.catalog.v1.dto.ProductOptionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/public/tenants/{tenantId}/product-options")
@RequiredArgsConstructor
public class PublicProductOptionController {

    private final ProductOptionService productOptionService;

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
