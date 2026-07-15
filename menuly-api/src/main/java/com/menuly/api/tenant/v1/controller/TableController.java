package com.menuly.api.tenant.v1.controller;

import com.menuly.api.tenant.service.TableService;
import com.menuly.api.tenant.v1.dto.TableRequest;
import com.menuly.api.tenant.v1.dto.TableResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenant/tables")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TENANT')")
public class TableController {

    private final TableService tableService;

    @PostMapping
    public ResponseEntity<TableResponse.Detail> createTable(
            @Valid @RequestBody TableRequest.Create request) {
        TableResponse.Detail detail = tableService.createTable(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TableResponse.Detail> getTableById(
            @PathVariable UUID id) {
        TableResponse.Detail detail = tableService.getTableById(id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<TableResponse.Detail>> getTablesByTenant() {
        List<TableResponse.Detail> details = tableService.getTablesByTenant();
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TableResponse.Detail> updateTable(
            @PathVariable UUID id,
            @Valid @RequestBody TableRequest.Update request) {
        TableResponse.Detail detail = tableService.updateTable(id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTable(
            @PathVariable UUID id) {
        tableService.deleteTable(id);
        return ResponseEntity.noContent().build();
    }
}
