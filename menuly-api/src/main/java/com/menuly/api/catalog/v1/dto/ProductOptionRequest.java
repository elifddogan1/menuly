package com.menuly.api.catalog.v1.dto;

import com.menuly.api.catalog.domain.model.ProductOptionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

public final class ProductOptionRequest {

    private ProductOptionRequest() {}

    @Getter
    @Setter
    public static class Create {
        @NotNull(message = "Product ID cannot be null")
        private UUID productId;

        @NotBlank(message = "Title cannot be blank")
        private String title;

        @NotNull(message = "Type cannot be null")
        private ProductOptionType type;

        @NotNull(message = "Required status cannot be null")
        private Boolean isRequired;
    }

    @Getter
    @Setter
    public static class Update {
        @NotBlank(message = "Title cannot be blank")
        private String title;

        @NotNull(message = "Type cannot be null")
        private ProductOptionType type;

        @NotNull(message = "Required status cannot be null")
        private Boolean isRequired;
    }
}
