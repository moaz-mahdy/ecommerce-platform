CREATE SCHEMA IF NOT EXISTS order_schema;

CREATE TABLE order_schema.orders
(
    id                      VARCHAR(36) PRIMARY KEY,
    user_id                 BIGINT    NOT NULL,
    order_number            VARCHAR(20)    NOT NULL UNIQUE,
    status                  VARCHAR(20)    NOT NULL,
    shipping_full_name      VARCHAR(255)   NOT NULL,
    shipping_phone_number   VARCHAR(20)    NOT NULL,
    shipping_street_address VARCHAR(500)   NOT NULL,
    shipping_city           VARCHAR(100)   NOT NULL,
    shipping_state          VARCHAR(100),
    shipping_postal_code    VARCHAR(20),
    shipping_country        VARCHAR(100)   NOT NULL,
    total_amount            DECIMAL(19, 2) NOT NULL,
    currency                VARCHAR(3)     NOT NULL DEFAULT 'EGP',
    ordered_at              TIMESTAMP      NOT NULL,
    confirmed_at            TIMESTAMP,
    shipped_at              TIMESTAMP,
    delivered_at            TIMESTAMP,
    cancelled_at            TIMESTAMP,
    cancellation_reason     VARCHAR(500),
    created_at              TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at              TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by              VARCHAR(255),
    updated_by              VARCHAR(255),

    CONSTRAINT chk_order_status CHECK (
        status IN ('PENDING', 'CONFIRMED', 'PAID', 'SHIPPED', 'DELIVERED', 'CANCELLED', 'FAILED')
        ),
    CONSTRAINT chk_total_amount_positive CHECK (total_amount >= 0)
);

CREATE TABLE order_schema.order_items
(
    id           VARCHAR(36) PRIMARY KEY,
    order_id     VARCHAR(36)    NOT NULL,
    product_id   BIGINT    NOT NULL,
    product_name VARCHAR(255)   NOT NULL,
    sku          VARCHAR(100)   NOT NULL,
    quantity     INTEGER        NOT NULL,
    unit_price   DECIMAL(19, 2) NOT NULL,
    total_price  DECIMAL(19, 2) NOT NULL,
    currency     VARCHAR(3)     NOT NULL DEFAULT 'EGP',
    created_at   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by   VARCHAR(255),
    updated_by   VARCHAR(255),

    CONSTRAINT fk_order_item_order
        FOREIGN KEY (order_id)
            REFERENCES order_schema.orders (id)
            ON DELETE CASCADE,

    CONSTRAINT chk_quantity_positive CHECK (quantity > 0),
    CONSTRAINT chk_unit_price_positive CHECK (unit_price >= 0),
    CONSTRAINT chk_total_price_positive CHECK (total_price >= 0)
);

ALTER TABLE order_schema.orders ADD COLUMN version BIGINT;
ALTER TABLE order_schema.order_items ADD COLUMN version BIGINT;

CREATE INDEX idx_order_number
    ON order_schema.orders (order_number);

CREATE INDEX idx_order_user_id
    ON order_schema.orders (user_id);

CREATE INDEX idx_order_status
    ON order_schema.orders (status);

CREATE INDEX idx_order_ordered_at
    ON order_schema.orders (ordered_at DESC);

CREATE INDEX idx_order_user_status
    ON order_schema.orders (user_id, status);

CREATE INDEX idx_order_item_order_id
    ON order_schema.order_items (order_id);

CREATE INDEX idx_order_item_product_id
    ON order_schema.order_items (product_id);

COMMENT
ON TABLE order_schema.orders
    IS 'Orders placed by customers';

COMMENT
ON TABLE order_schema.order_items
    IS 'Items within an order';

COMMENT
ON COLUMN order_schema.orders.order_number
    IS 'Unique order identifier (e.g., ORD-20250203-12345)';

COMMENT
ON COLUMN order_schema.orders.status
    IS 'Order status (PENDING, CONFIRMED, PAID, SHIPPED, DELIVERED, CANCELLED, FAILED)';

COMMENT
ON COLUMN order_schema.orders.total_amount
    IS 'Total order amount including all items';

COMMENT
ON COLUMN order_schema.orders.ordered_at
    IS 'When the order was placed';

COMMENT
ON COLUMN order_schema.orders.confirmed_at
    IS 'When the order was confirmed (stock reserved)';

COMMENT
ON COLUMN order_schema.orders.shipped_at
    IS 'When the order was shipped';

COMMENT
ON COLUMN order_schema.orders.delivered_at
    IS 'When the order was delivered';

COMMENT
ON COLUMN order_schema.orders.cancelled_at
    IS 'When the order was cancelled';

-- COMMENTS على أعمدة جدول order_items

COMMENT
ON COLUMN order_schema.order_items.quantity
    IS 'Number of units ordered';

COMMENT
ON COLUMN order_schema.order_items.unit_price
    IS 'Price per unit at the time of order';

COMMENT
ON COLUMN order_schema.order_items.total_price
    IS 'Total price for this item (unit_price × quantity)';
