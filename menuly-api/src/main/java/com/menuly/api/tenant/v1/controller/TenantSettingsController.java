package com.menuly.api.tenant.v1.controller;

import com.menuly.api.security.TenantContextHolder;
import com.menuly.api.tenant.service.TenantService;
import com.menuly.api.tenant.v1.dto.TenantRequest;
import com.menuly.api.tenant.v1.dto.TenantResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenant/settings")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TENANT')")
public class TenantSettingsController {

    private final TenantService tenantService;

    @GetMapping
    public ResponseEntity<TenantResponse.Detail> getSettings() {
        UUID tenantId = TenantContextHolder.getTenantId();
        TenantResponse.Detail detail = tenantService.getTenantById(tenantId);
        return ResponseEntity.ok(detail);
    }

    @PutMapping
    public ResponseEntity<TenantResponse.Detail> updateSettings(
            @Valid @RequestBody TenantRequest.UpdateSettings request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        TenantResponse.Detail detail = tenantService.updateTenantSettings(
                tenantId, request.getPaymentFlowType(), request.getSettingsPassword());
        return ResponseEntity.ok(detail);
    }

    @PostMapping("/verify")
    public ResponseEntity<Void> verifySettingsPassword(
            @Valid @RequestBody TenantRequest.VerifySettingsPassword request) {
        UUID tenantId = TenantContextHolder.getTenantId();
        tenantService.verifySettingsPassword(tenantId, request.getPassword());
        return ResponseEntity.ok().build();
    }
}
