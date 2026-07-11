package com.menuly.api.tenant.entity;

import com.menuly.api.common.entity.TenantBaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Entity
@jakarta.persistence.Table(name = "tables", indexes = {
    @Index(name = "idx_tables_tenant_is_deleted", columnList = "tenant_id, is_deleted"),
    @Index(name = "idx_tables_tenant_id", columnList = "tenant_id, id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Table extends TenantBaseEntity {

    @Column(name = "table_no", nullable = false, length = 50)
    private String tableNo;

    @Column(name = "qr_hash", nullable = false, unique = true, length = 100)
    private String qrHash;
}
