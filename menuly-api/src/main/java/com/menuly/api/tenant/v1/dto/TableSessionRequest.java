package com.menuly.api.tenant.v1.dto;

import com.menuly.api.tenant.entity.enums.PaymentStatus;
import com.menuly.api.tenant.entity.enums.SessionStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

public final class TableSessionRequest {

    private TableSessionRequest() {}

    @Getter
    @Setter
    public static class Create {
        @NotNull(message = "Table ID cannot be null")
        private UUID tableId;
    }

    @Getter
    @Setter
    public static class UpdateStatus {
        @NotNull(message = "Session status cannot be null")
        private SessionStatus sessionStatus;

        @NotNull(message = "Payment status cannot be null")
        private PaymentStatus paymentStatus;
    }
}
