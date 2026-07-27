package com.menuly.api.catalog.v1.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class ProductResponse {

    private ProductResponse() {}

    @Getter
    @Setter
    @Builder
    public static class Detail {
        private UUID id;
        private UUID tenantId;
        private UUID categoryId;
        private String categoryName;
        private String name;
        private String description;
        private BigDecimal price;
        private String imageUrl;
        private boolean isAvailable;
        private List<ProductOptionResponse.Detail> options;
        private int preparationComplexity;
        private OffsetDateTime createdAt;
        private OffsetDateTime updatedAt;
    }
}
