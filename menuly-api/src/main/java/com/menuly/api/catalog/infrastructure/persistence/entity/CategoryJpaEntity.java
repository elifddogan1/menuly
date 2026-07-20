package com.menuly.api.catalog.infrastructure.persistence.entity;

import com.menuly.api.common.entity.TenantBaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "categories", indexes = {
    @Index(name = "idx_categories_tenant_is_deleted", columnList = "tenant_id, is_deleted"),
    @Index(name = "idx_categories_tenant_id", columnList = "tenant_id, id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class CategoryJpaEntity extends TenantBaseEntity {

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @lombok.Builder.Default
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;
}