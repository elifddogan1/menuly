package com.menuly.api.tenant.v1.dto;

import com.menuly.api.tenant.entity.enums.PaymentStatus;
import com.menuly.api.tenant.entity.enums.SessionStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class TableSessionResponse {

    private TableSessionResponse() {}

    @Getter
    @Setter
    @Builder
    public static class Detail {
        private UUID id;
        private UUID tenantId;
        private UUID tableId;
        private String tableNo;
        private SessionStatus sessionStatus;
        private PaymentStatus paymentStatus;
        private BigDecimal totalAmount;
        private OffsetDateTime createdAt;
        private OffsetDateTime updatedAt;
    }
}
