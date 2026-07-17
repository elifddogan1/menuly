package com.menuly.api.tenant.entity;

import com.menuly.api.common.entity.BaseEntity;
import com.menuly.api.tenant.entity.enums.PaymentFlowType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@jakarta.persistence.Table(name = "tenants")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tenant extends BaseEntity {

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "slug", nullable = false, unique = true, length = 100)
    private String slug;

    @Builder.Default
    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_flow_type", nullable = false, length = 50)
    private PaymentFlowType paymentFlowType;

    @Builder.Default
    @Column(name = "settings_password", nullable = false)
    private String settingsPassword = "1234";

}
