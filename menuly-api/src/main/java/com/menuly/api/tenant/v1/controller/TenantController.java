package com.menuly.api.tenant.v1.controller;

import java.util.List;
import java.util.UUID;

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

import com.menuly.api.tenant.service.TenantService;
import com.menuly.api.tenant.v1.dto.TenantRequest;
import com.menuly.api.tenant.v1.dto.TenantResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/admin/tenants")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class TenantController {

    private final TenantService tenantService;

    @PostMapping
    public ResponseEntity<TenantResponse.Detail> createTenant(@Valid @RequestBody TenantRequest.Create request) {
        TenantResponse.Detail detail = tenantService.createTenant(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantResponse.Detail> getTenantById(@PathVariable UUID id) {
        TenantResponse.Detail detail = tenantService.getTenantById(id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<TenantResponse.Detail>> getAllTenants() {
        List<TenantResponse.Detail> details = tenantService.getAllTenants();
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TenantResponse.Detail> updateTenant(
            @PathVariable UUID id,
            @Valid @RequestBody TenantRequest.Update request) {
        TenantResponse.Detail detail = tenantService.updateTenant(id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTenant(@PathVariable UUID id) {
        tenantService.deleteTenant(id);
        return ResponseEntity.noContent().build();
    }
}
