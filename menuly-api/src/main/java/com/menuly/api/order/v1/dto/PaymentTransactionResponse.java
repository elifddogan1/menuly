package com.menuly.api.order.v1.dto;

import com.menuly.api.order.entity.enums.PaymentMethod;
import com.menuly.api.order.entity.enums.PaymentTransactionStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class PaymentTransactionResponse {

    private PaymentTransactionResponse() {}

    @Getter
    @Setter
    @Builder
    public static class Detail {
        private UUID id;
        private UUID tenantId;
        private UUID tableSessionId;
        private UUID orderId;
        private BigDecimal amount;
        private PaymentMethod paymentMethod;
        private String paymentProvider;
        private String transactionReference;
        private PaymentTransactionStatus status;
        private String rawProviderResponse;
        private OffsetDateTime createdAt;
        private OffsetDateTime updatedAt;
    }
}
