-- 1. Ürünlere zorluk skoru ekleme (1: Çok kolay, 5: Çok zor)
ALTER TABLE products ADD COLUMN preparation_complexity INT NOT NULL DEFAULT 1;

-- 2. Restoran bazlı ML katsayılarını tutacak tablo
CREATE TABLE tenant_ml_models (
    tenant_id UUID PRIMARY KEY REFERENCES tenants(id) ON DELETE CASCADE,
    theta DOUBLE PRECISION[] NOT NULL DEFAULT ARRAY[5.0, 2.0, 1.0], -- Katsayı dizisi
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- 3. Sipariş bazlı ML tahmin ve gerçekleşen süre detayları tablosu
CREATE TABLE order_predictions (
    order_id UUID PRIMARY KEY REFERENCES orders(id) ON DELETE CASCADE,
    estimated_preparation_time INT,    -- Tahmin edilen hazırlık süresi (dakika)
    actual_preparation_time INT,       -- Gerçekleşen hazırlık süresi (dakika)
    features DOUBLE PRECISION[] NOT NULL, -- Sipariş anındaki girdiler (Örn: ARRAY[3.0, 4.0])
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
