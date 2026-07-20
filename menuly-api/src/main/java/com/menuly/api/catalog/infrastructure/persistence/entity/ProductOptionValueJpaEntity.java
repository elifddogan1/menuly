package com.menuly.api.catalog.infrastructure.persistence.entity;

import java.math.BigDecimal;

import com.menuly.api.common.entity.TenantBaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@jakarta.persistence.Table(name = "product_option_values", indexes = {
    @Index(name = "idx_product_option_values_tenant_is_deleted", columnList = "tenant_id, is_deleted"),
    @Index(name = "idx_product_option_values_tenant_id", columnList = "tenant_id, id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ProductOptionValueJpaEntity extends TenantBaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "option_id", nullable = false)
    private ProductOptionJpaEntity option;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Builder.Default
    @Column(name = "additional_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal additionalPrice = BigDecimal.ZERO;
}
