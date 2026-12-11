CREATE TABLE restaurants (
    id          BIGSERIAL PRIMARY KEY,
    owner_id    UUID         NOT NULL,              -- id пользователя из identity-service
    name        VARCHAR(100) NOT NULL,
    address     VARCHAR(200) NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL,
    version     BIGINT       NOT NULL DEFAULT 0
);
CREATE INDEX idx_restaurants_owner ON restaurants (owner_id);

CREATE TABLE menu_items (
    id             BIGSERIAL PRIMARY KEY,
    restaurant_id  BIGINT         NOT NULL REFERENCES restaurants (id) ON DELETE CASCADE,
    name           VARCHAR(100)   NOT NULL,
    description    VARCHAR(500),
    price          NUMERIC(10, 2) NOT NULL CHECK (price > 0),
    stock          INT            NOT NULL CHECK (stock >= 0),  -- БД тоже не даст уйти в минус
    available      BOOLEAN        NOT NULL DEFAULT TRUE,
    version        BIGINT         NOT NULL DEFAULT 0
);
CREATE INDEX idx_menu_items_restaurant ON menu_items (restaurant_id);

-- Резервы под заказы (сага). order_id — первичный ключ → идемпотентность.
CREATE TABLE stock_reservations (
    order_id    UUID        PRIMARY KEY,
    status      VARCHAR(20) NOT NULL CHECK (status IN ('RESERVED', 'REJECTED', 'RELEASED')),
    created_at  TIMESTAMPTZ NOT NULL
);

CREATE TABLE reservation_items (
    order_id      UUID   NOT NULL REFERENCES stock_reservations (order_id) ON DELETE CASCADE,
    menu_item_id  BIGINT NOT NULL,
    quantity      INT    NOT NULL CHECK (quantity > 0)
);
CREATE INDEX idx_reservation_items_order ON reservation_items (order_id);
