package com.menuly.api.tenant.v1.controller;

import com.menuly.api.common.qrcode.QrCodeService;
import com.menuly.api.tenant.service.TableService;
import com.menuly.api.tenant.v1.dto.TableRequest;
import com.menuly.api.tenant.v1.dto.TableResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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
    private final QrCodeService qrCodeService;

    @Value("${app.frontend-base-url}")
    private String frontendBaseUrl;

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

    @GetMapping("/{id}/qr")
    public ResponseEntity<byte[]> getTableQrCode(
            @PathVariable UUID id,
            @RequestParam(value = "width", defaultValue = "300") int width,
            @RequestParam(value = "height", defaultValue = "300") int height) {
        TableResponse.Detail table = tableService.getTableById(id);
        
        String qrContent = String.format("%s/menu/%s?table=%s", 
                frontendBaseUrl, table.getTenantId(), table.getQrHash());
        
        byte[] qrImage = qrCodeService.generateQrCodePng(qrContent, width, height);
        
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(qrImage);
    }

    @GetMapping(value = "/{id}/qr/svg", produces = MediaType.APPLICATION_XML_VALUE)
    public ResponseEntity<String> getTableQrCodeSvg(
            @PathVariable UUID id,
            @RequestParam(value = "width", defaultValue = "300") int width,
            @RequestParam(value = "height", defaultValue = "300") int height) {
        TableResponse.Detail table = tableService.getTableById(id);
        
        String qrContent = String.format("%s/menu/%s?table=%s", 
                frontendBaseUrl, table.getTenantId(), table.getQrHash());
        
        String qrSvg = qrCodeService.generateQrCodeSvg(qrContent, width, height);
        
        return ResponseEntity.ok(qrSvg);
    }
}
