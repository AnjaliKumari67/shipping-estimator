-- V1: Initial schema

CREATE TABLE IF NOT EXISTS sellers (
    id                        BIGSERIAL PRIMARY KEY,
    name                      VARCHAR(255) NOT NULL,
    phone                     VARCHAR(20),
    lat                       DOUBLE PRECISION NOT NULL,
    lng                       DOUBLE PRECISION NOT NULL,
    gst_number                VARCHAR(20),
    seller_rating             DOUBLE PRECISION DEFAULT 5.0,
    pickup_availability_window VARCHAR(20) DEFAULT '09:00-18:00',
    is_active                 BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS customers (
    id                       BIGSERIAL PRIMARY KEY,
    name                     VARCHAR(255) NOT NULL,
    phone                    VARCHAR(20),
    lat                      DOUBLE PRECISION NOT NULL,
    lng                      DOUBLE PRECISION NOT NULL,
    gst_number               VARCHAR(20),
    pincode                  VARCHAR(10),
    tier                     VARCHAR(20) DEFAULT 'BRONZE',
    credit_limit             DOUBLE PRECISION DEFAULT 10000.0,
    preferred_delivery_slot  VARCHAR(20) DEFAULT 'MORNING',
    is_active                BOOLEAN DEFAULT TRUE,
    created_at               TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS warehouses (
    id               BIGSERIAL PRIMARY KEY,
    name             VARCHAR(255) NOT NULL,
    lat              DOUBLE PRECISION NOT NULL,
    lng              DOUBLE PRECISION NOT NULL,
    pincode          VARCHAR(10),
    capacity_kg      DOUBLE PRECISION DEFAULT 50000.0,
    operating_hours  VARCHAR(20) DEFAULT '08:00-20:00',
    contact_number   VARCHAR(20),
    is_active        BOOLEAN DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS products (
    id                  BIGSERIAL PRIMARY KEY,
    name                VARCHAR(255) NOT NULL,
    price               DOUBLE PRECISION NOT NULL,
    weight_kg           DOUBLE PRECISION NOT NULL DEFAULT 1.0,
    length_cm           DOUBLE PRECISION DEFAULT 10.0,
    width_cm            DOUBLE PRECISION DEFAULT 10.0,
    height_cm           DOUBLE PRECISION DEFAULT 10.0,
    hsn_code            VARCHAR(20),
    category            VARCHAR(100),
    is_perishable       BOOLEAN DEFAULT FALSE,
    is_fragile          BOOLEAN DEFAULT FALSE,
    mrp                 DOUBLE PRECISION,
    min_order_quantity  INTEGER DEFAULT 1,
    seller_id           BIGINT REFERENCES sellers(id)
);

CREATE INDEX IF NOT EXISTS idx_warehouses_active ON warehouses(is_active);
CREATE INDEX IF NOT EXISTS idx_products_seller   ON products(seller_id);
CREATE INDEX IF NOT EXISTS idx_customers_active  ON customers(is_active);
