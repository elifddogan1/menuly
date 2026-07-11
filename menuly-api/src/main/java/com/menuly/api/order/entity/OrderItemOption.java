package com.menuly.api.order.entity;

import java.math.BigDecimal;
import java.util.UUID;

import com.menuly.api.common.entity.TenantBaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "order_item_options", indexes = {
    @Index(name = "idx_order_item_options_tenant_is_deleted", columnList = "tenant_id, is_deleted"),
    @Index(name = "idx_order_item_options_tenant_id", columnList = "tenant_id, id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class OrderItemOption extends TenantBaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_item_id", nullable = false)
    private OrderItem orderItem;

    @Column(name = "option_value_id", nullable = false)
    private UUID optionValueId;

    @Column(name = "option_title", nullable = false, length = 150)
    private String optionTitle;

    @Column(name = "value_name", nullable = false, length = 150)
    private String valueName;

    @Column(name = "additional_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal additionalPrice;
}
