package com.menuly.api.catalog.v1.controller;

import com.menuly.api.catalog.service.ProductService;
import com.menuly.api.catalog.v1.dto.ProductRequest;
import com.menuly.api.catalog.v1.dto.ProductResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponse.Detail> createProduct(
            @PathVariable UUID tenantId,
            @Valid @RequestBody ProductRequest.Create request) {
        ProductResponse.Detail detail = productService.createProduct(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse.Detail> getProductById(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        ProductResponse.Detail detail = productService.getProductById(tenantId, id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse.Detail>> getProducts(
            @PathVariable UUID tenantId,
            @ModelAttribute ProductRequest.Search search) {
        List<ProductResponse.Detail> details = productService.getProducts(tenantId, search);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse.Detail> updateProduct(
            @PathVariable UUID tenantId,
            @PathVariable UUID id,
            @Valid @RequestBody ProductRequest.Update request) {
        ProductResponse.Detail detail = productService.updateProduct(tenantId, id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        productService.deleteProduct(tenantId, id);
        return ResponseEntity.noContent().build();
    }
}
