package com.menuly.api.tenant.entity;

import java.math.BigDecimal;

import com.menuly.api.common.entity.TenantBaseEntity;
import com.menuly.api.tenant.entity.enums.PaymentStatus;
import com.menuly.api.tenant.entity.enums.SessionStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@jakarta.persistence.Table(name = "table_sessions", indexes = {
    @Index(name = "idx_table_sessions_tenant_is_deleted", columnList = "tenant_id, is_deleted"),
    @Index(name = "idx_table_sessions_tenant_id", columnList = "tenant_id, id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class TableSession extends TenantBaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "table_id", nullable = false)
    private Table table;

    @Enumerated(EnumType.STRING)
    @Column(name = "session_status", nullable = false, length = 50)
    private SessionStatus sessionStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 50)
    private PaymentStatus paymentStatus;

    @Builder.Default
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;
}
