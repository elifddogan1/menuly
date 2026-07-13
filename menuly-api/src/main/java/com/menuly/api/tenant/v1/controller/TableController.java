package com.menuly.api.tenant.v1.controller;

import com.menuly.api.tenant.service.TableService;
import com.menuly.api.tenant.v1.dto.TableRequest;
import com.menuly.api.tenant.v1.dto.TableResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/tables")
@RequiredArgsConstructor
public class TableController {

    private final TableService tableService;

    @PostMapping
    public ResponseEntity<TableResponse.Detail> createTable(
            @PathVariable UUID tenantId,
            @Valid @RequestBody TableRequest.Create request) {
        TableResponse.Detail detail = tableService.createTable(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TableResponse.Detail> getTableById(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        TableResponse.Detail detail = tableService.getTableById(tenantId, id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<TableResponse.Detail>> getTablesByTenant(@PathVariable UUID tenantId) {
        List<TableResponse.Detail> details = tableService.getTablesByTenant(tenantId);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TableResponse.Detail> updateTable(
            @PathVariable UUID tenantId,
            @PathVariable UUID id,
            @Valid @RequestBody TableRequest.Update request) {
        TableResponse.Detail detail = tableService.updateTable(tenantId, id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTable(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        tableService.deleteTable(tenantId, id);
        return ResponseEntity.noContent().build();
    }
}
