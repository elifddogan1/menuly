package com.menuly.api.tenant.v1.dto;

import com.menuly.api.tenant.entity.enums.PaymentFlowType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

public final class TenantRequest {

    private TenantRequest() {}

    @Getter
    @Setter
    public static class Create {
        @NotBlank(message = "Name cannot be blank")
        private String name;

        @NotBlank(message = "Slug cannot be blank")
        private String slug;

        @NotNull(message = "Payment flow type cannot be null")
        private PaymentFlowType paymentFlowType;
    }

    @Getter
    @Setter
    public static class Update {
        @NotBlank(message = "Name cannot be blank")
        private String name;

        @NotNull(message = "Payment flow type cannot be null")
        private PaymentFlowType paymentFlowType;

        @NotNull(message = "Active status cannot be null")
        private Boolean isActive;
    }

    @Getter
    @Setter
    public static class UpdateSettings {
        @NotNull(message = "Payment flow type cannot be null")
        private PaymentFlowType paymentFlowType;

        private String settingsPassword;
    }

    @Getter
    @Setter
    public static class VerifySettingsPassword {
        @NotBlank(message = "Password cannot be blank")
        private String password;
    }
}
