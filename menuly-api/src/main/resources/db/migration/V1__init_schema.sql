-- UUID üretimi için PostgreSQL extension'ını etkinleştiriyoruz
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 1. tenants Tablosu (BaseEntity'den türediği için tenant_id kolonu içermez)
CREATE TABLE tenants (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(100) NOT NULL UNIQUE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    payment_flow_type VARCHAR(50) NOT NULL
);

-- 2. tables Tablosu (TenantBaseEntity'den türediği için tenant_id içerir)
CREATE TABLE tables (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    tenant_id UUID NOT NULL,
    table_no VARCHAR(50) NOT NULL,
    qr_hash VARCHAR(100) NOT NULL UNIQUE
);

CREATE INDEX idx_tables_tenant_is_deleted ON tables (tenant_id, is_deleted);
CREATE INDEX idx_tables_tenant_id ON tables (tenant_id, id);

-- 3. table_sessions Tablosu
CREATE TABLE table_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    tenant_id UUID NOT NULL,
    table_id UUID NOT NULL REFERENCES tables(id),
    session_status VARCHAR(50) NOT NULL,
    payment_status VARCHAR(50) NOT NULL,
    total_amount NUMERIC(10, 2) NOT NULL DEFAULT 0.00
);

CREATE INDEX idx_table_sessions_tenant_is_deleted ON table_sessions (tenant_id, is_deleted);
CREATE INDEX idx_table_sessions_tenant_id ON table_sessions (tenant_id, id);

-- 4. categories Tablosu
CREATE TABLE categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    tenant_id UUID NOT NULL,
    name VARCHAR(100) NOT NULL,
    display_order INTEGER NOT NULL DEFAULT 0
);

CREATE INDEX idx_categories_tenant_is_deleted ON categories (tenant_id, is_deleted);
CREATE INDEX idx_categories_tenant_id ON categories (tenant_id, id);

-- 5. products Tablosu
CREATE TABLE products (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    tenant_id UUID NOT NULL,
    category_id UUID NOT NULL REFERENCES categories(id),
    name VARCHAR(255) NOT NULL,
    description TEXT,
    price NUMERIC(10, 2) NOT NULL,
    image_url VARCHAR(512),
    is_available BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_products_tenant_is_deleted ON products (tenant_id, is_deleted);
CREATE INDEX idx_products_tenant_id ON products (tenant_id, id);

-- 6. product_options Tablosu
CREATE TABLE product_options (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    tenant_id UUID NOT NULL,
    product_id UUID NOT NULL REFERENCES products(id),
    title VARCHAR(150) NOT NULL,
    type VARCHAR(50) NOT NULL,
    is_required BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE INDEX idx_product_options_tenant_is_deleted ON product_options (tenant_id, is_deleted);
CREATE INDEX idx_product_options_tenant_id ON product_options (tenant_id, id);

-- 7. product_option_values Tablosu
CREATE TABLE product_option_values (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    tenant_id UUID NOT NULL,
    option_id UUID NOT NULL REFERENCES product_options(id),
    name VARCHAR(150) NOT NULL,
    additional_price NUMERIC(10, 2) NOT NULL DEFAULT 0.00
);

CREATE INDEX idx_product_option_values_tenant_is_deleted ON product_option_values (tenant_id, is_deleted);
CREATE INDEX idx_product_option_values_tenant_id ON product_option_values (tenant_id, id);

-- 8. orders Tablosu
CREATE TABLE orders (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    tenant_id UUID NOT NULL,
    table_session_id UUID NOT NULL REFERENCES table_sessions(id),
    status VARCHAR(50) NOT NULL,
    total_amount NUMERIC(10, 2) NOT NULL,
    order_note TEXT
);

CREATE INDEX idx_orders_tenant_is_deleted ON orders (tenant_id, is_deleted);
CREATE INDEX idx_orders_tenant_id ON orders (tenant_id, id);

-- 9. order_items Tablosu
CREATE TABLE order_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    tenant_id UUID NOT NULL,
    order_id UUID NOT NULL REFERENCES orders(id),
    product_id UUID NOT NULL, -- snapshot referans
    product_name VARCHAR(255) NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price NUMERIC(10, 2) NOT NULL
);

CREATE INDEX idx_order_items_tenant_is_deleted ON order_items (tenant_id, is_deleted);
CREATE INDEX idx_order_items_tenant_id ON order_items (tenant_id, id);

-- 10. order_item_options Tablosu
CREATE TABLE order_item_options (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    tenant_id UUID NOT NULL,
    order_item_id UUID NOT NULL REFERENCES order_items(id),
    option_value_id UUID NOT NULL, -- snapshot referans
    option_title VARCHAR(150) NOT NULL,
    value_name VARCHAR(150) NOT NULL,
    additional_price NUMERIC(10, 2) NOT NULL
);

CREATE INDEX idx_order_item_options_tenant_is_deleted ON order_item_options (tenant_id, is_deleted);
CREATE INDEX idx_order_item_options_tenant_id ON order_item_options (tenant_id, id);

-- 11. payment_transactions Tablosu
CREATE TABLE payment_transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_deleted BOOLEAN NOT NULL DEFAULT FALSE,
    tenant_id UUID NOT NULL,
    table_session_id UUID NOT NULL REFERENCES table_sessions(id),
    order_id UUID REFERENCES orders(id), -- Nullable
    amount NUMERIC(10, 2) NOT NULL,
    payment_method VARCHAR(50) NOT NULL,
    payment_provider VARCHAR(100) NOT NULL,
    transaction_reference VARCHAR(255),
    status VARCHAR(50) NOT NULL,
    raw_provider_response JSONB
);

CREATE INDEX idx_payment_transactions_tenant_is_deleted ON payment_transactions (tenant_id, is_deleted);
CREATE INDEX idx_payment_transactions_tenant_id ON payment_transactions (tenant_id, id);
