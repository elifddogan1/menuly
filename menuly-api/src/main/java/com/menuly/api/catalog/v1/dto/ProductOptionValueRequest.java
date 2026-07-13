package com.menuly.api.catalog.v1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.UUID;

public final class ProductOptionValueRequest {

    private ProductOptionValueRequest() {}

    @Getter
    @Setter
    public static class Create {
        @NotNull(message = "Option ID cannot be null")
        private UUID optionId;

        @NotBlank(message = "Name cannot be blank")
        private String name;

        @NotNull(message = "Additional price cannot be null")
        private BigDecimal additionalPrice;
    }

    @Getter
    @Setter
    public static class Update {
        @NotBlank(message = "Name cannot be blank")
        private String name;

        @NotNull(message = "Additional price cannot be null")
        private BigDecimal additionalPrice;
    }
}
