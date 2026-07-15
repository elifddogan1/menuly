package com.menuly.api.catalog.v1.controller;

import com.menuly.api.catalog.service.ProductOptionValueService;
import com.menuly.api.catalog.v1.dto.ProductOptionValueResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/public/tenants/{tenantId}/product-option-values")
@RequiredArgsConstructor
public class PublicProductOptionValueController {

    private final ProductOptionValueService productOptionValueService;

    @GetMapping("/{id}")
    public ResponseEntity<ProductOptionValueResponse.Detail> getOptionValueById(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        ProductOptionValueResponse.Detail detail = productOptionValueService.getOptionValueByIdForPublic(tenantId, id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping("/option/{optionId}")
    public ResponseEntity<List<ProductOptionValueResponse.Detail>> getOptionValuesByOptionId(
            @PathVariable UUID tenantId,
            @PathVariable UUID optionId) {
        List<ProductOptionValueResponse.Detail> details = productOptionValueService.getOptionValuesByOptionIdForPublic(tenantId, optionId);
        return ResponseEntity.ok(details);
    }
}
