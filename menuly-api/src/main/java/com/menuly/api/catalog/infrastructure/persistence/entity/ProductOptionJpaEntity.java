package com.menuly.api.catalog.infrastructure.persistence.entity;

import com.menuly.api.catalog.domain.model.ProductOptionType;
import com.menuly.api.common.entity.TenantBaseEntity;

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
@jakarta.persistence.Table(name = "product_options", indexes = {
    @Index(name = "idx_product_options_tenant_is_deleted", columnList = "tenant_id, is_deleted"),
    @Index(name = "idx_product_options_tenant_id", columnList = "tenant_id, id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ProductOptionJpaEntity extends TenantBaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductJpaEntity product;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 50)
    private ProductOptionType type;

    @Builder.Default
    @Column(name = "is_required", nullable = false)
    private boolean isRequired = false;
}
