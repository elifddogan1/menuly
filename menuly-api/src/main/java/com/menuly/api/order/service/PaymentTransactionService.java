package com.menuly.api.order.service;

import com.menuly.api.order.entity.PaymentTransaction;
import com.menuly.api.order.mapper.PaymentTransactionMapper;
import com.menuly.api.order.repository.PaymentTransactionRepository;
import com.menuly.api.order.v1.dto.PaymentTransactionRequest;
import com.menuly.api.order.v1.dto.PaymentTransactionResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaymentTransactionService {

    private final PaymentTransactionRepository paymentTransactionRepository;
    private final PaymentTransactionMapper paymentTransactionMapper;

    @Transactional
    public PaymentTransactionResponse.Detail saveTransaction(PaymentTransaction transaction) {
        log.info("Saving payment transaction for tenantId: {}", transaction.getTenantId());
        PaymentTransaction savedTransaction = paymentTransactionRepository.save(transaction);
        return paymentTransactionMapper.toDetail(savedTransaction);
    }

    public PaymentTransactionResponse.Detail getTransactionById(UUID tenantId, UUID id) {
        log.info("Fetching payment transaction by id: {} for tenantId: {}", id, tenantId);
        PaymentTransaction transaction = paymentTransactionRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Payment transaction not found with id: " + id + " for tenant: " + tenantId));
        return paymentTransactionMapper.toDetail(transaction);
    }

    public List<PaymentTransactionResponse.Detail> getTransactions(UUID tenantId, PaymentTransactionRequest.Search search) {
        log.info("Fetching payment transactions for tenantId: {} with search criteria", tenantId);
        List<PaymentTransaction> transactions;
        if (search != null) {
            transactions = paymentTransactionRepository.searchTransactions(
                    tenantId, search.getStatus(), search.getPaymentMethod(), search.getTableSessionId(), search.getOrderId()
            );
        } else {
            transactions = paymentTransactionRepository.findByTenantIdAndIsDeletedFalse(tenantId);
        }
        return transactions.stream()
                .map(paymentTransactionMapper::toDetail)
                .collect(Collectors.toList());
    }

    @Transactional
    public PaymentTransactionResponse.Detail updateTransactionStatus(UUID tenantId, UUID id, PaymentTransactionRequest.UpdateStatus request) {
        log.info("Updating payment transaction status for id: {} for tenantId: {}", id, tenantId);
        PaymentTransaction transaction = paymentTransactionRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Payment transaction not found with id: " + id + " for tenant: " + tenantId));

        transaction.setStatus(request.getStatus());
        if (request.getTransactionReference() != null) {
            transaction.setTransactionReference(request.getTransactionReference());
        }
        if (request.getRawProviderResponse() != null) {
            transaction.setRawProviderResponse(request.getRawProviderResponse());
        }

        PaymentTransaction updatedTransaction = paymentTransactionRepository.save(transaction);
        return paymentTransactionMapper.toDetail(updatedTransaction);
    }

    @Transactional
    public void deleteTransaction(UUID tenantId, UUID id) {
        log.info("Soft deleting payment transaction with id: {} for tenantId: {}", id, tenantId);
        PaymentTransaction transaction = paymentTransactionRepository.findByIdAndTenantIdAndIsDeletedFalse(id, tenantId)
                .orElseThrow(() -> new RuntimeException("Payment transaction not found with id: " + id + " for tenant: " + tenantId));

        transaction.setDeleted(true);
        paymentTransactionRepository.save(transaction);
    }
}
