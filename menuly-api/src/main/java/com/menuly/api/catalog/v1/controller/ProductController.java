package com.menuly.api.catalog.v1.controller;

import com.menuly.api.catalog.service.ProductService;
import com.menuly.api.catalog.v1.dto.ProductRequest;
import com.menuly.api.catalog.v1.dto.ProductResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenant/products")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TENANT')")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<ProductResponse.Detail> createProduct(
            @Valid @RequestBody ProductRequest.Create request) {
        ProductResponse.Detail detail = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse.Detail> getProductById(
            @PathVariable UUID id) {
        ProductResponse.Detail detail = productService.getProductByIdForTenant(id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse.Detail>> getProducts(
            @ModelAttribute ProductRequest.Search search) {
        List<ProductResponse.Detail> details = productService.getProductsForTenant(search);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse.Detail> updateProduct(
            @PathVariable UUID id,
            @Valid @RequestBody ProductRequest.Update request) {
        ProductResponse.Detail detail = productService.updateProduct(id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable UUID id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
