package com.menuly.api.catalog.domain.model;

import java.util.UUID;

public class ProductOption {
    private final UUID id;
    private final UUID tenantId;
    private final UUID productId;
    private String title;
    private ProductOptionType type;
    private boolean isRequired;
    private boolean deleted;

    // 1. Yeni Seçenek Oluştururken Kullanılacak Constructor
    public ProductOption(UUID tenantId, UUID productId, String title, ProductOptionType type, boolean isRequired) {
        validate(productId, title, type);
        this.id = UUID.randomUUID();
        this.tenantId = tenantId;
        this.productId = productId;
        this.title = title;
        this.type = type;
        this.isRequired = isRequired;
        this.deleted = false;
    }

    // 2. Veritabanından (Adaptörden) Var olan Seçeneği Yüklerken Kullanılacak Constructor
    public ProductOption(UUID id, UUID tenantId, UUID productId, String title, ProductOptionType type, boolean isRequired, boolean deleted) {
        validate(productId, title, type);
        this.id = id;
        this.tenantId = tenantId;
        this.productId = productId;
        this.title = title;
        this.type = type;
        this.isRequired = isRequired;
        this.deleted = deleted;
    }

    // İş Davranışları
    public void updateDetails(String title, ProductOptionType type, boolean isRequired) {
        validate(this.productId, title, type);
        this.title = title;
        this.type = type;
        this.isRequired = isRequired;
    }

    public void markAsDeleted() {
        this.deleted = true;
    }

    private void validate(UUID productId, String title, ProductOptionType type) {
        if (productId == null) {
            throw new IllegalArgumentException("Ürün ID boş olamaz.");
        }
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Seçenek başlığı boş olamaz.");
        }
        if (title.length() > 150) {
            throw new IllegalArgumentException("Seçenek başlığı 150 karakterden uzun olamaz.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Seçenek türü boş olamaz.");
        }
    }

    // Getter'lar
    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public UUID getProductId() { return productId; }
    public String getTitle() { return title; }
    public ProductOptionType getType() { return type; }
    public boolean isRequired() { return isRequired; }
    public boolean isDeleted() { return deleted; }
}
