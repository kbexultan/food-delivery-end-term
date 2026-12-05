-- Демо-пользователи. ADMIN создаётся только здесь: через /auth/register его получить нельзя.
-- Пароли (для README): admin@food.local / Admin123!, owner@food.local / Owner123!, customer@food.local / Customer123!
-- В БД лежат только BCrypt-хеши, не сами пароли.
-- UUID фиксированные, чтобы menu/order могли ссылаться на этих пользователей в своих seed-данных.

INSERT INTO users (id, email, password_hash, full_name, phone, role, enabled, created_at)
VALUES ('00000000-0000-0000-0000-000000000001', 'admin@food.local',
        '$2a$10$uxGaiWXxuCd0XVMmU0DCPuufFQjrtt6QChUJsqeUPoqCJKCkaS3yW',
        'Demo Admin', '+77000000001', 'ADMIN', TRUE, now()),
       ('00000000-0000-0000-0000-000000000002', 'owner@food.local',
        '$2a$10$vvL0wB5cp9J3OqOpidT.S.UZ8W/pbIUCEoPqXdOcFHmHhFOvK3/fm',
        'Demo Restaurant Owner', '+77000000002', 'RESTAURANT_OWNER', TRUE, now()),
       ('00000000-0000-0000-0000-000000000003', 'customer@food.local',
        '$2a$10$hyrV5zrZR67Xs16QOecvT.tHZVk9rNLbBewhFcAJ/pk7oFo4NkEtK',
        'Demo Customer', '+77000000003', 'CUSTOMER', TRUE, now());

INSERT INTO addresses (id, user_id, label, city, street, building, apartment, is_default, created_at)
VALUES ('00000000-0000-0000-0000-000000000101', '00000000-0000-0000-0000-000000000003',
        'Home', 'Astana', 'Kabanbay Batyr', '53', '10', TRUE, now());
