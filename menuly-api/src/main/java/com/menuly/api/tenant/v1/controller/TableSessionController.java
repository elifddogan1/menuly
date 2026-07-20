package com.menuly.api.tenant.v1.controller;

import com.menuly.api.tenant.service.TableSessionService;
import com.menuly.api.tenant.v1.dto.TableSessionRequest;
import com.menuly.api.tenant.v1.dto.TableSessionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenant/table-sessions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TENANT')")
public class TableSessionController {

    private final TableSessionService tableSessionService;

    @GetMapping("/search")
    public ResponseEntity<Page<TableSessionResponse.Detail>> searchSessions(
            @org.springdoc.core.annotations.ParameterObject TableSessionRequest.Search search) {
        Page<TableSessionResponse.Detail> details = tableSessionService.searchSessions(search);
        return ResponseEntity.ok(details);
    }

    @GetMapping
    public ResponseEntity<List<TableSessionResponse.Detail>> getSessionsByTenant() {
        List<TableSessionResponse.Detail> details = tableSessionService.getSessionsByTenant();
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<TableSessionResponse.Detail> updateSessionStatus(
            @PathVariable UUID id,
            @Valid @RequestBody TableSessionRequest.UpdateStatus request) {
        TableSessionResponse.Detail detail = tableSessionService.updateSessionStatus(id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSession(
            @PathVariable UUID id) {
        tableSessionService.deleteSession(id);
        return ResponseEntity.noContent().build();
    }
}
