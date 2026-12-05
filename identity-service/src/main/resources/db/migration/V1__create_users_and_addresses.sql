CREATE TABLE users
(
    id            UUID PRIMARY KEY,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    phone         VARCHAR(20),
    role          VARCHAR(20)  NOT NULL,
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    version       BIGINT       NOT NULL DEFAULT 0,
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT ck_users_role CHECK (role IN ('CUSTOMER', 'RESTAURANT_OWNER', 'ADMIN'))
);

CREATE TABLE addresses
(
    id         UUID PRIMARY KEY,
    user_id    UUID         NOT NULL,
    label      VARCHAR(50)  NOT NULL,
    city       VARCHAR(100) NOT NULL,
    street     VARCHAR(150) NOT NULL,
    building   VARCHAR(20)  NOT NULL,
    apartment  VARCHAR(20),
    is_default BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT fk_addresses_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

-- Адреса всегда ищем по пользователю ("мои адреса"), поэтому индекс по user_id
CREATE INDEX idx_addresses_user_id ON addresses (user_id);
