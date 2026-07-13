package com.menuly.api.catalog.v1.dto;

import com.menuly.api.catalog.entity.enums.ProductOptionType;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class ProductOptionResponse {

    private ProductOptionResponse() {}

    @Getter
    @Setter
    @Builder
    public static class Detail {
        private UUID id;
        private UUID tenantId;
        private UUID productId;
        private String title;
        private ProductOptionType type;
        private boolean isRequired;
        private List<ProductOptionValueResponse.Detail> values;
        private OffsetDateTime createdAt;
        private OffsetDateTime updatedAt;
    }
}
