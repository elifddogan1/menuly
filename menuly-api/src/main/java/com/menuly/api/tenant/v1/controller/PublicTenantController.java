package com.menuly.api.tenant.v1.controller;

import com.menuly.api.tenant.service.TenantService;
import com.menuly.api.tenant.v1.dto.TenantResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/public/tenants/{tenantId}")
@RequiredArgsConstructor
public class PublicTenantController {

    private final TenantService tenantService;

    @GetMapping
    public ResponseEntity<TenantResponse.Detail> getTenantById(@PathVariable UUID tenantId) {
        TenantResponse.Detail detail = tenantService.getTenantById(tenantId);
        return ResponseEntity.ok(detail);
    }
}
