package com.menuly.api.catalog.domain.model;

import java.util.UUID;

public class Category {
    private final UUID id;
    private final UUID tenantId; // TenantId eklendi!
    private String name;
    private Integer displayOrder;
    private boolean deleted;

    // 1. Yeni Kategori Oluştururken Kullanılacak Constructor
    public Category(UUID tenantId, String name, Integer displayOrder) {
        validateName(name);
        this.id = UUID.randomUUID();
        this.tenantId = tenantId;
        this.name = name;
        this.displayOrder = displayOrder != null ? displayOrder : 0;
        this.deleted = false;
    }

    // 2. Veritabanından (Adaptörden) Var olan Kategoriyi Yüklerken Kullanılacak Constructor
    public Category(UUID id, UUID tenantId, String name, Integer displayOrder, boolean deleted) {
        validateName(name);
        this.id = id;
        this.tenantId = tenantId;
        this.name = name;
        this.displayOrder = displayOrder != null ? displayOrder : 0;
        this.deleted = deleted;
    }

    // İş Davranışları
    public void updateDetails(String newName, Integer newDisplayOrder) {
        validateName(newName);
        this.name = newName;
        if (newDisplayOrder != null) {
            this.displayOrder = newDisplayOrder;
        }
    }

    public void markAsDeleted() {
        this.deleted = true;
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Kategori adı boş olamaz.");
        }
        if (name.length() > 100) {
            throw new IllegalArgumentException("Kategori adı 100 karakterden uzun olamaz.");
        }
    }

    // Getter'lar
    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; } // TenantId Getter'ı eklendi!
    public String getName() { return name; }
    public Integer getDisplayOrder() { return displayOrder; }
    public boolean isDeleted() { return deleted; }
}