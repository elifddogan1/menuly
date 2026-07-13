package com.menuly.api.catalog.v1.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

public final class CategoryRequest {

    private CategoryRequest() {}

    @Getter
    @Setter
    public static class Create {
        @NotBlank(message = "Name cannot be blank")
        private String name;

        @NotNull(message = "Display order cannot be null")
        private Integer displayOrder;
    }

    @Getter
    @Setter
    public static class Update {
        @NotBlank(message = "Name cannot be blank")
        private String name;

        @NotNull(message = "Display order cannot be null")
        private Integer displayOrder;
    }

    @Getter
    @Setter
    public static class Search {
        private String name;
    }
}
