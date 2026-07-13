package com.menuly.api.order.v1.controller;

import com.menuly.api.order.facade.PaymentTransactionFacade;
import com.menuly.api.order.service.PaymentTransactionService;
import com.menuly.api.order.v1.dto.PaymentTransactionRequest;
import com.menuly.api.order.v1.dto.PaymentTransactionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenants/{tenantId}/payment-transactions")
@RequiredArgsConstructor
public class PaymentTransactionController {

    private final PaymentTransactionFacade paymentTransactionFacade;
    private final PaymentTransactionService paymentTransactionService;

    @PostMapping
    public ResponseEntity<PaymentTransactionResponse.Detail> createTransaction(
            @PathVariable UUID tenantId,
            @Valid @RequestBody PaymentTransactionRequest.Create request) {
        PaymentTransactionResponse.Detail detail = paymentTransactionFacade.createTransaction(tenantId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentTransactionResponse.Detail> getTransactionById(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        PaymentTransactionResponse.Detail detail = paymentTransactionService.getTransactionById(tenantId, id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<PaymentTransactionResponse.Detail>> getTransactions(
            @PathVariable UUID tenantId,
            @ModelAttribute PaymentTransactionRequest.Search search) {
        List<PaymentTransactionResponse.Detail> details = paymentTransactionService.getTransactions(tenantId, search);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<PaymentTransactionResponse.Detail> updateTransactionStatus(
            @PathVariable UUID tenantId,
            @PathVariable UUID id,
            @Valid @RequestBody PaymentTransactionRequest.UpdateStatus request) {
        PaymentTransactionResponse.Detail detail = paymentTransactionService.updateTransactionStatus(tenantId, id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(
            @PathVariable UUID tenantId,
            @PathVariable UUID id) {
        paymentTransactionService.deleteTransaction(tenantId, id);
        return ResponseEntity.noContent().build();
    }
}
