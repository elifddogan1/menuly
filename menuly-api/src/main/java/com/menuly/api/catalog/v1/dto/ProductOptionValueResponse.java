package com.menuly.api.catalog.v1.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class ProductOptionValueResponse {

    private ProductOptionValueResponse() {}

    @Getter
    @Setter
    @Builder
    public static class Detail {
        private UUID id;
        private UUID tenantId;
        private UUID optionId;
        private String name;
        private BigDecimal additionalPrice;
        private OffsetDateTime createdAt;
        private OffsetDateTime updatedAt;
    }
}
