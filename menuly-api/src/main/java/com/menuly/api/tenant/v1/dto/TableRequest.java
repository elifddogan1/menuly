package com.menuly.api.tenant.v1.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

public final class TableRequest {

    private TableRequest() {}

    @Getter
    @Setter
    public static class Create {
        @NotBlank(message = "Table number cannot be blank")
        private String tableNo;

        @NotBlank(message = "QR hash cannot be blank")
        private String qrHash;
    }

    @Getter
    @Setter
    public static class Update {
        @NotBlank(message = "Table number cannot be blank")
        private String tableNo;

        @NotBlank(message = "QR hash cannot be blank")
        private String qrHash;
    }
}
