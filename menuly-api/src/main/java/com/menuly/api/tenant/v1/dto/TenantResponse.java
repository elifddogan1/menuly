package com.menuly.api.tenant.v1.dto;

import com.menuly.api.tenant.entity.enums.PaymentFlowType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class TenantResponse {

    private TenantResponse() {}

    @Getter
    @Setter
    @Builder
    public static class Detail {
        private UUID id;
        private String name;
        private String slug;
        private boolean isActive;
        private PaymentFlowType paymentFlowType;
        private OffsetDateTime createdAt;
        private OffsetDateTime updatedAt;
    }
}
