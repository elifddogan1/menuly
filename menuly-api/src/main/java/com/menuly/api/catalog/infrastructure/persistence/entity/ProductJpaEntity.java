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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@jakarta.persistence.Table(name = "products", indexes = {
    @Index(name = "idx_products_tenant_is_deleted", columnList = "tenant_id, is_deleted"),
    @Index(name = "idx_products_tenant_id", columnList = "tenant_id, id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ProductJpaEntity extends TenantBaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private CategoryJpaEntity category;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "image_url", length = 512)
    private String imageUrl;

    @lombok.Builder.Default
    @Column(name = "is_available", nullable = false)
    private boolean isAvailable = true;

        @lombok.Builder.Default
    @Column(name = "preparation_complexity", nullable = false)
    private int preparationComplexity = 1;

}
