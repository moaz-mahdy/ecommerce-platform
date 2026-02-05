CREATE SCHEMA IF NOT EXISTS product_schema;

CREATE TABLE product_schema.categories
(
    id                 VARCHAR(36) PRIMARY KEY,
    name               VARCHAR(100)        NOT NULL,
    slug               VARCHAR(150) UNIQUE NOT NULL,
    description        TEXT,
    parent_category_id VARCHAR(36),
    child_category_ids VARCHAR(1000),
    display_order      INTEGER             NOT NULL DEFAULT 0,
    is_active          BOOLEAN             NOT NULL DEFAULT true,
    created_at         TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by         VARCHAR(100),
    updated_at         TIMESTAMP,
    updated_by         VARCHAR(100),
    version            BIGINT              NOT NULL DEFAULT 0,

    CONSTRAINT fk_category_parent FOREIGN KEY (parent_category_id)
        REFERENCES product_schema.categories (id) ON DELETE CASCADE
);

CREATE INDEX idx_categories_parent ON product_schema.categories (parent_category_id);
CREATE INDEX idx_categories_active ON product_schema.categories (is_active);
CREATE INDEX idx_categories_slug ON product_schema.categories (slug);

CREATE TABLE product_schema.products
(
    id                VARCHAR(36) PRIMARY KEY,
    name              VARCHAR(200)        NOT NULL,
    slug              VARCHAR(250) UNIQUE NOT NULL,
    description       TEXT,
    short_description VARCHAR(500),
    vendor_id         VARCHAR(36)         NOT NULL,
    category_id       VARCHAR(36)         NOT NULL,
    base_price        DECIMAL(19, 2)      NOT NULL,
    currency          VARCHAR(3)          NOT NULL DEFAULT 'EGP',
    weight_value      DECIMAL(10, 2),
    weight_unit       VARCHAR(10),
    length            DECIMAL(10, 2),
    width             DECIMAL(10, 2),
    height            DECIMAL(10, 2),
    dimension_unit    VARCHAR(10),
    status            VARCHAR(20)         NOT NULL DEFAULT 'DRAFT',
    brand             VARCHAR(100),
    tags              VARCHAR(500),
    created_at        TIMESTAMP           NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by        VARCHAR(100),
    updated_at        TIMESTAMP,
    updated_by        VARCHAR(100),
    version           BIGINT              NOT NULL DEFAULT 0,

    CONSTRAINT fk_product_category FOREIGN KEY (category_id)
        REFERENCES product_schema.categories (id),
    CONSTRAINT chk_product_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED', 'OUT_OF_STOCK')),
    CONSTRAINT chk_product_price CHECK (base_price > 0)
);

CREATE INDEX idx_products_vendor ON product_schema.products (vendor_id);
CREATE INDEX idx_products_category ON product_schema.products (category_id);
CREATE INDEX idx_products_status ON product_schema.products (status);
CREATE INDEX idx_products_slug ON product_schema.products (slug);
CREATE INDEX idx_products_created ON product_schema.products (created_at DESC);

CREATE TABLE product_schema.product_images
(
    id            VARCHAR(36) PRIMARY KEY,
    product_id    VARCHAR(36)  NOT NULL,
    url           VARCHAR(500) NOT NULL,
    alt_text      VARCHAR(200),
    is_primary    BOOLEAN      NOT NULL DEFAULT false,
    display_order INTEGER      NOT NULL DEFAULT 0,

    CONSTRAINT fk_image_product FOREIGN KEY (product_id)
        REFERENCES product_schema.products (id) ON DELETE CASCADE
);


CREATE INDEX idx_images_product ON product_schema.product_images (product_id);
CREATE INDEX idx_images_primary ON product_schema.product_images (product_id, is_primary);

CREATE TABLE product_schema.product_variants
(
    id             VARCHAR(36) PRIMARY KEY,
    product_id     VARCHAR(36)        NOT NULL,
    sku            VARCHAR(50) UNIQUE NOT NULL,
    price          DECIMAL(19, 2)     NOT NULL,
    currency       VARCHAR(3)         NOT NULL DEFAULT 'EGP',
    attributes     TEXT,
    available      BOOLEAN            NOT NULL DEFAULT true,
    stock_quantity INTEGER            NOT NULL DEFAULT 0,
    created_at     TIMESTAMP          NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by     VARCHAR(100),
    updated_at     TIMESTAMP,
    updated_by     VARCHAR(100),
    version        BIGINT             NOT NULL DEFAULT 0,

    CONSTRAINT fk_variant_product FOREIGN KEY (product_id)
        REFERENCES product_schema.products (id) ON DELETE CASCADE,
    CONSTRAINT chk_variant_price CHECK (price > 0),
    CONSTRAINT chk_variant_stock CHECK (stock_quantity >= 0)
);

CREATE INDEX idx_variants_product ON product_schema.product_variants (product_id);
CREATE INDEX idx_variants_sku ON product_schema.product_variants (sku);
CREATE INDEX idx_variants_available ON product_schema.product_variants (available);

INSERT INTO product_schema.categories
(id, name, slug, description, parent_category_id, display_order, is_active, created_at, version)
VALUES ('cat-electronics', 'Electronics', 'electronics', 'Electronic devices and accessories', NULL, 1, true,
        CURRENT_TIMESTAMP, 0),
       ('cat-fashion', 'Fashion', 'fashion', 'Clothing, shoes, and accessories', NULL, 2, true, CURRENT_TIMESTAMP, 0),
       ('cat-home', 'Home & Kitchen', 'home-kitchen', 'Home appliances and kitchenware', NULL, 3, true,
        CURRENT_TIMESTAMP, 0),
       ('cat-books', 'Books', 'books', 'Books and publications', NULL, 4, true, CURRENT_TIMESTAMP, 0),
       ('cat-sports', 'Sports & Outdoors', 'sports-outdoors', 'Sports equipment and outdoor gear', NULL, 5, true,
        CURRENT_TIMESTAMP, 0);

INSERT INTO product_schema.categories
(id, name, slug, description, parent_category_id, display_order, is_active, created_at, version)
VALUES ('cat-laptops', 'Laptops', 'laptops', 'Laptops and notebooks', 'cat-electronics', 1, true, CURRENT_TIMESTAMP, 0),
       ('cat-phones', 'Smartphones', 'smartphones', 'Mobile phones and smartphones', 'cat-electronics', 2, true,
        CURRENT_TIMESTAMP, 0),
       ('cat-tablets', 'Tablets', 'tablets', 'Tablet computers', 'cat-electronics', 3, true, CURRENT_TIMESTAMP, 0),
       ('cat-accessories', 'Accessories', 'accessories', 'Electronic accessories', 'cat-electronics', 4, true,
        CURRENT_TIMESTAMP, 0);

UPDATE product_schema.categories
SET child_category_ids = 'cat-laptops,cat-phones,cat-tablets,cat-accessories'
WHERE id = 'cat-electronics';

COMMENT
ON TABLE product_schema.products IS 'Products catalog';
COMMENT
ON TABLE product_schema.categories IS 'Product categories (tree structure)';
COMMENT
ON TABLE product_schema.product_images IS 'Product images';
COMMENT
ON TABLE product_schema.product_variants IS 'Product variants (SKUs)';