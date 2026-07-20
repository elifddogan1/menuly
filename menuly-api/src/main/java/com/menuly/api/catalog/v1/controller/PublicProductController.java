package com.menuly.api.catalog.v1.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.menuly.api.catalog.application.ProductApplicationService;
import com.menuly.api.catalog.v1.dto.ProductRequest;
import com.menuly.api.catalog.v1.dto.ProductResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/public/tenants/{tenantId}/products")
@RequiredArgsConstructor
public class PublicProductController {

    private final ProductApplicationService productService;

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
            @org.springdoc.core.annotations.ParameterObject ProductRequest.Search search) {
        List<ProductResponse.Detail> details = productService.getProductsForPublic(tenantId, search);
        return ResponseEntity.ok(details);
    }
}
