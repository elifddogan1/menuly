package com.menuly.api.order.v1.controller;

import com.menuly.api.order.service.PaymentTransactionService;
import com.menuly.api.order.v1.dto.PaymentTransactionRequest;
import com.menuly.api.order.v1.dto.PaymentTransactionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tenant/payment-transactions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('TENANT')")
public class PaymentTransactionController {

    private final PaymentTransactionService paymentTransactionService;

    @GetMapping("/{id}")
    public ResponseEntity<PaymentTransactionResponse.Detail> getTransactionById(
            @PathVariable UUID id) {
        PaymentTransactionResponse.Detail detail = paymentTransactionService.getTransactionByIdForTenant(id);
        return ResponseEntity.ok(detail);
    }

    @GetMapping
    public ResponseEntity<List<PaymentTransactionResponse.Detail>> getTransactions(
            @org.springdoc.core.annotations.ParameterObject PaymentTransactionRequest.Search search) {
        List<PaymentTransactionResponse.Detail> details = paymentTransactionService.getTransactionsForTenant(search);
        return ResponseEntity.ok(details);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<PaymentTransactionResponse.Detail> updateTransactionStatus(
            @PathVariable UUID id,
            @Valid @RequestBody PaymentTransactionRequest.UpdateStatus request) {
        PaymentTransactionResponse.Detail detail = paymentTransactionService.updateTransactionStatus(id, request);
        return ResponseEntity.ok(detail);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(
            @PathVariable UUID id) {
        paymentTransactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }
}
