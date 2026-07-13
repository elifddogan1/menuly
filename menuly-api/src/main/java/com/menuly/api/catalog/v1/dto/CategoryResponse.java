package com.menuly.api.catalog.v1.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class CategoryResponse {

    private CategoryResponse() {}

    @Getter
    @Setter
    @Builder
    public static class Detail {
        private UUID id;
        private UUID tenantId;
        private String name;
        private Integer displayOrder;
        private OffsetDateTime createdAt;
        private OffsetDateTime updatedAt;
    }
}
