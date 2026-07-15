package com.menuly.api.tenant.v1.controller;

import com.menuly.api.tenant.service.TableSessionService;
import com.menuly.api.tenant.v1.dto.TableSessionRequest;
import com.menuly.api.tenant.v1.dto.TableSessionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/public/tenants/{tenantId}/table-sessions")
@RequiredArgsConstructor
public class PublicTableSessionController {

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
}
