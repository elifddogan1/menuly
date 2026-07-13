package com.menuly.api.tenant.v1.controller;

import com.menuly.api.tenant.service.TableSessionService;
import com.menuly.api.tenant.v1.dto.TableSessionRequest;
import com.menuly.api.tenant.v1.dto.TableSessionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/table-sessions")
@RequiredArgsConstructor
public class TableSessionController {

    private final TableSessionService tableSessionService;

    @PostMapping
    public ResponseEntity<TableSessionResponse.Detail> createSession(
            @PathVariable UUID tenantId,
            @Valid @RequestBody TableSessionRequest.Create request) {
        TableSessionResponse.Detail detail = tableSessionService.createSession(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TableSessionResponse.Detail> getSessionById(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        TableSessionResponse.Detail detail = tableSessionService.getSessionById(tenantId, id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<TableSessionResponse.Detail>> getSessionsByTenant(@PathVariable UUID tenantId) {
        List<TableSessionResponse.Detail> details = tableSessionService.getSessionsByTenant(tenantId);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<TableSessionResponse.Detail> updateSessionStatus(
            @PathVariable UUID tenantId,
            @PathVariable UUID id,
            @Valid @RequestBody TableSessionRequest.UpdateStatus request) {
        TableSessionResponse.Detail detail = tableSessionService.updateSessionStatus(tenantId, id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSession(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        tableSessionService.deleteSession(tenantId, id);
        return ResponseEntity.noContent().build();
    }
}
