package com.menuly.api.tenant.v1.controller;

import com.menuly.api.tenant.service.TableService;
import com.menuly.api.tenant.v1.dto.TableResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/public/tenants/{tenantId}/tables")
@RequiredArgsConstructor
public class PublicTableController {

    private final TableService tableService;

    @GetMapping("/hash/{qrHash}")
    public ResponseEntity<TableResponse.Detail> getTableByQrHash(
            @PathVariable UUID tenantId,
            @PathVariable String qrHash) {
        TableResponse.Detail detail = tableService.getTableByQrHash(tenantId, qrHash);
        return ResponseEntity.ok(detail);
    }
}
