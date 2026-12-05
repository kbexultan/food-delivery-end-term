CREATE TABLE orders (
    id             UUID PRIMARY KEY,
    customer_id    BIGINT         NOT NULL,
    restaurant_id  BIGINT         NOT NULL,
    status         VARCHAR(20)    NOT NULL,
    total_amount   NUMERIC(12, 2) NOT NULL,
    cancel_reason  VARCHAR(255),
    created_at     TIMESTAMPTZ    NOT NULL,
    updated_at     TIMESTAMPTZ    NOT NULL,
    version        BIGINT         NOT NULL DEFAULT 0
);

CREATE TABLE order_items (
    id            BIGSERIAL PRIMARY KEY,
    order_id      UUID           NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    menu_item_id  BIGINT         NOT NULL,
    item_name     VARCHAR(255)   NOT NULL,
    unit_price    NUMERIC(12, 2) NOT NULL,
    quantity      INT            NOT NULL CHECK (quantity > 0)
);

CREATE INDEX idx_orders_customer ON orders (customer_id);
CREATE INDEX idx_orders_restaurant ON orders (restaurant_id);
CREATE INDEX idx_orders_status ON orders (status);
CREATE INDEX idx_order_items_order ON order_items (order_id);
