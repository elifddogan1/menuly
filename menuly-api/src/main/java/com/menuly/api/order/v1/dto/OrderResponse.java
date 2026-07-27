package com.menuly.api.order.v1.dto;

import com.menuly.api.order.entity.enums.OrderStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class OrderResponse {

    private OrderResponse() {}

    @Getter
    @Setter
    @Builder
    public static class Detail {
        private UUID id;
        private UUID tenantId;
        private UUID tableSessionId;
        private String tableNo;
        private OrderStatus status;
        private BigDecimal totalAmount;
        private String orderNote;
        private String cancelReason;
        private List<ItemDetail> orderItems;
        private Integer estimatedPreparationTime;
        private OffsetDateTime createdAt;
        private OffsetDateTime updatedAt;
    }

    @Getter
    @Setter
    @Builder
    public static class ItemDetail {
        private UUID id;
        private UUID productId;
        private String productName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private List<ItemOptionDetail> orderItemOptions;
        private OffsetDateTime createdAt;
        private OffsetDateTime updatedAt;
    }

    @Getter
    @Setter
    @Builder
    public static class ItemOptionDetail {
        private UUID id;
        private UUID optionValueId;
        private String optionTitle;
        private String valueName;
        private BigDecimal additionalPrice;
        private OffsetDateTime createdAt;
        private OffsetDateTime updatedAt;
    }
}
