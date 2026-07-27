package com.menuly.api.catalog.v1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.util.UUID;

public final class ProductRequest {

    private ProductRequest() {}

    @Getter
    @Setter
    public static class Create {
        @NotNull(message = "Category ID cannot be null")
        private UUID categoryId;

        @NotBlank(message = "Name cannot be blank")
        private String name;

        private String description;

        @NotNull(message = "Price cannot be null")
        private BigDecimal price;

        private String imageUrl;

        private Boolean isAvailable;

        private Integer preparationComplexity;
    }

    @Getter
    @Setter
    public static class Update {
        @NotNull(message = "Category ID cannot be null")
        private UUID categoryId;

        @NotBlank(message = "Name cannot be blank")
        private String name;

        private String description;

        @NotNull(message = "Price cannot be null")
        private BigDecimal price;

        private String imageUrl;

        @NotNull(message = "Availability status cannot be null")
        private Boolean isAvailable;

        private Integer preparationComplexity;
    }

    @Getter
    @Setter
    public static class Search {
        private UUID categoryId;
        private String name;
        private BigDecimal minPrice;
        private BigDecimal maxPrice;
        private Boolean isAvailable;
    }
}
