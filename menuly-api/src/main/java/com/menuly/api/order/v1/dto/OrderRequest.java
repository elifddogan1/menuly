package com.menuly.api.order.v1.dto;

import com.menuly.api.order.entity.enums.OrderStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.util.List;
import java.util.UUID;

public final class OrderRequest {

    private OrderRequest() {}

    @Getter
    @Setter
    public static class Create {
        @NotNull(message = "Table session ID cannot be null")
        private UUID tableSessionId;

        private String orderNote;

        @NotEmpty(message = "Order items cannot be empty")
        @Valid
        private List<Item> items;
    }

    @Getter
    @Setter
    public static class Item {
        @NotNull(message = "Product ID cannot be null")
        private UUID productId;

        @NotNull(message = "Quantity cannot be null")
        private Integer quantity;

        @Valid
        private List<ItemOption> options;
    }

    @Getter
    @Setter
    public static class ItemOption {
        @NotNull(message = "Option value ID cannot be null")
        private UUID optionValueId;
    }

    @Getter
    @Setter
    public static class Update {
        @NotNull(message = "Order status cannot be null")
        private OrderStatus status;

        private String orderNote;

        private String cancelReason;
    }

    @Getter
    @Setter
    public static class Search {
        private OrderStatus status;
        private UUID tableSessionId;
    }
}
