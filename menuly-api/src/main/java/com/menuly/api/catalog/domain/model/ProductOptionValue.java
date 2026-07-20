package com.menuly.api.catalog.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public class ProductOptionValue {
    private final UUID id;
    private final UUID tenantId;
    private final UUID optionId;
    private String name;
    private BigDecimal additionalPrice;
    private boolean deleted;

    // 1. Yeni Değer Oluştururken Kullanılacak Constructor
    public ProductOptionValue(UUID tenantId, UUID optionId, String name, BigDecimal additionalPrice) {
        validate(optionId, name, additionalPrice);
        this.id = UUID.randomUUID();
        this.tenantId = tenantId;
        this.optionId = optionId;
        this.name = name;
        this.additionalPrice = additionalPrice != null ? additionalPrice : BigDecimal.ZERO;
        this.deleted = false;
    }

    // 2. Veritabanından (Adaptörden) Var olan Değeri Yüklerken Kullanılacak Constructor
    public ProductOptionValue(UUID id, UUID tenantId, UUID optionId, String name, BigDecimal additionalPrice, boolean deleted) {
        validate(optionId, name, additionalPrice);
        this.id = id;
        this.tenantId = tenantId;
        this.optionId = optionId;
        this.name = name;
        this.additionalPrice = additionalPrice != null ? additionalPrice : BigDecimal.ZERO;
        this.deleted = deleted;
    }

    // İş Davranışları
    public void updateDetails(String name, BigDecimal additionalPrice) {
        validate(this.optionId, name, additionalPrice);
        this.name = name;
        this.additionalPrice = additionalPrice != null ? additionalPrice : BigDecimal.ZERO;
    }

    public void markAsDeleted() {
        this.deleted = true;
    }

    private void validate(UUID optionId, String name, BigDecimal additionalPrice) {
        if (optionId == null) {
            throw new IllegalArgumentException("Seçenek ID boş olamaz.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Değer adı boş olamaz.");
        }
        if (name.length() > 150) {
            throw new IllegalArgumentException("Değer adı 150 karakterden uzun olamaz.");
        }
        if (additionalPrice != null && additionalPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Ek ücret negatif olamaz.");
        }
    }

    // Getter'lar
    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public UUID getOptionId() { return optionId; }
    public String getName() { return name; }
    public BigDecimal getAdditionalPrice() { return additionalPrice; }
    public boolean isDeleted() { return deleted; }
}
