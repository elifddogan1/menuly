package com.menuly.api.tenant.v1.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;
import java.util.UUID;

public final class TableResponse {

    private TableResponse() {}

    @Getter
    @Setter
    @Builder
    public static class Detail {
        private UUID id;
        private UUID tenantId;
        private String tableNo;
        private String qrHash;
        private OffsetDateTime createdAt;
        private OffsetDateTime updatedAt;
    }
}
