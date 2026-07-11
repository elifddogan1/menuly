package com.menuly.api.common.entity;


import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * TenantBaseEntity is a base class for multi-tenant entities.
 * It inherits id, auditing fields (createdAt, updatedAt), and soft delete flag (isDeleted) from {@link BaseEntity}.
 *
 * <p><strong>Performance Note:</strong>
 * All concrete tables implementing TenantBaseEntity MUST define composite indexes on:
 * <ul>
 *   <li>{@code (tenant_id, is_deleted)}</li>
 *   <li>{@code (tenant_id, id)}</li>
 * </ul>
 * This ensures that queries in the shared schema target the specific tenant's data directly
 * and avoid full-table scans.
 * </p>
 *
 * <p><strong>Example Subclass Definition:</strong>
 * <pre>{@code
 * @Entity
 * @Table(name = "some_tenant_data", indexes = {
 *     @Index(name = "idx_some_tenant_data_tenant_is_deleted", columnList = "tenant_id, is_deleted"),
 *     @Index(name = "idx_some_tenant_data_tenant_id", columnList = "tenant_id, id")
 * })
 * public class SomeTenantData extends TenantBaseEntity {
 *     // ...
 * }
 * }</pre>
 * </p>
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@MappedSuperclass
public abstract class TenantBaseEntity extends BaseEntity {

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;
}
