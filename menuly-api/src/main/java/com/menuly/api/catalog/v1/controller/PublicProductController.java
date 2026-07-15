package com.menuly.api.catalog.v1.controller;

import com.menuly.api.catalog.service.ProductService;
import com.menuly.api.catalog.v1.dto.ProductResponse;
import com.menuly.api.catalog.v1.dto.ProductRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/public/tenants/{tenantId}/products")
@RequiredArgsConstructor
public class PublicProductController {

    private final ProductService productService;

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse.Detail> getProductById(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        ProductResponse.Detail detail = productService.getProductByIdForPublic(tenantId, id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse.Detail>> getProducts(
            @PathVariable UUID tenantId,
            @ModelAttribute ProductRequest.Search search) {
        List<ProductResponse.Detail> details = productService.getProductsForPublic(tenantId, search);
        return ResponseEntity.ok(details);
    }
}
