package com.menuly.api.catalog.domain.model;

import java.math.BigDecimal;
import java.util.UUID;

public class Product {
    private final UUID id;
    private final UUID tenantId;
    private UUID categoryId;
    private String name;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private boolean available;
    private boolean deleted;
    private int preparationComplexity;

    // 1. Yeni Ürün Oluştururken Kullanılacak Constructor
    public Product(UUID tenantId, UUID categoryId, String name, String description, BigDecimal price, String imageUrl, int preparationComplexity) {
        validate(categoryId, name, price, imageUrl, preparationComplexity);
        this.id = UUID.randomUUID();
        this.tenantId = tenantId;
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl;
        this.available = true;
        this.deleted = false;
        this.preparationComplexity = preparationComplexity;
    }

    // 2. Veritabanından (Adaptörden) Var olan Ürünü Yüklerken Kullanılacak Constructor
    public Product(UUID id, UUID tenantId, UUID categoryId, String name, String description, BigDecimal price, String imageUrl, boolean available, boolean deleted, int preparationComplexity) {
        validate(categoryId, name, price, imageUrl, preparationComplexity);
        this.id = id;
        this.tenantId = tenantId;
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl;
        this.available = available;
        this.deleted = deleted;
        this.preparationComplexity = preparationComplexity;
    }

    // İş Davranışları
    public void updateDetails(UUID categoryId, String name, String description, BigDecimal price, String imageUrl, boolean available, int preparationComplexity) {
        validate(categoryId, name, price, imageUrl, preparationComplexity);
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl;
        this.available = available;
        this.preparationComplexity = preparationComplexity;
    }

    public void markAsDeleted() {
        this.deleted = true;
    }

    public void deactivate() {
        this.available = false;
    }

    private void validate(UUID categoryId, String name, BigDecimal price, String imageUrl, int preparationComplexity) {
        if (categoryId == null) {
            throw new IllegalArgumentException("Kategori ID boş olamaz.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Ürün adı boş olamaz.");
        }
        if (name.length() > 255) {
            throw new IllegalArgumentException("Ürün adı 255 karakterden uzun olamaz.");
        }
        if (price == null) {
            throw new IllegalArgumentException("Ürün fiyatı boş olamaz.");
        }
        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Ürün fiyatı negatif olamaz.");
        }
        if (imageUrl != null && imageUrl.length() > 512) {
            throw new IllegalArgumentException("Görsel URL 512 karakterden uzun olamaz.");
        }
        if (preparationComplexity < 1 || preparationComplexity > 5) {
            throw new IllegalArgumentException("Hazırlık zorluğu 1 ile 5 arasında olmalıdır.");
        }
    }

    // Getter'lar
    public UUID getId() { return id; }
    public UUID getTenantId() { return tenantId; }
    public UUID getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public BigDecimal getPrice() { return price; }
    public String getImageUrl() { return imageUrl; }
    public boolean isAvailable() { return available; }
    public boolean isDeleted() { return deleted; }
    public int getPreparationComplexity() { return preparationComplexity; }
}
