package com.menuly.api.order.mapper;

import com.menuly.api.order.entity.PaymentTransaction;
import com.menuly.api.order.v1.dto.PaymentTransactionResponse;
import org.springframework.stereotype.Component;

@Component
public class PaymentTransactionMapper {

    public PaymentTransactionResponse.Detail toDetail(PaymentTransaction transaction) {
        if (transaction == null) {
            return null;
        }

        return PaymentTransactionResponse.Detail.builder()
                .id(transaction.getId())
                .tenantId(transaction.getTenantId())
                .tableSessionId(transaction.getTableSession() != null ? transaction.getTableSession().getId() : null)
                .orderId(transaction.getOrder() != null ? transaction.getOrder().getId() : null)
                .amount(transaction.getAmount())
                .paymentMethod(transaction.getPaymentMethod())
                .paymentProvider(transaction.getPaymentProvider())
                .transactionReference(transaction.getTransactionReference())
                .status(transaction.getStatus())
                .rawProviderResponse(transaction.getRawProviderResponse())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .build();
    }
}
