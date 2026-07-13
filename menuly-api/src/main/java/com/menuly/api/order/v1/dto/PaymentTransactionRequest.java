package com.menuly.api.order.v1.dto;

import com.menuly.api.order.entity.enums.PaymentMethod;
import com.menuly.api.order.entity.enums.PaymentTransactionStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.UUID;

public final class PaymentTransactionRequest {

    private PaymentTransactionRequest() {}

    @Getter
    @Setter
    public static class Create {
        @NotNull(message = "Table session ID cannot be null")
        private UUID tableSessionId;

        private UUID orderId;

        @NotNull(message = "Amount cannot be null")
        private BigDecimal amount;

        @NotNull(message = "Payment method cannot be null")
        private PaymentMethod paymentMethod;

        @NotNull(message = "Payment provider cannot be null")
        private String paymentProvider;

        private String transactionReference;

        private String rawProviderResponse;
    }

    @Getter
    @Setter
    public static class UpdateStatus {
        @NotNull(message = "Payment transaction status cannot be null")
        private PaymentTransactionStatus status;

        private String transactionReference;

        private String rawProviderResponse;
    }

    @Getter
    @Setter
    public static class Search {
        private PaymentTransactionStatus status;
        private PaymentMethod paymentMethod;
        private UUID tableSessionId;
        private UUID orderId;
    }
}
