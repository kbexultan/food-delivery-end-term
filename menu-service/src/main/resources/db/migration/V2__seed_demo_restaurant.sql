-- Демо-ресторан владельца owner@food.local (id из сида identity-service, V2__seed_demo_users.sql).
-- На пустой базе получит id = 1, позиции — 1, 2, 3.
INSERT INTO restaurants (owner_id, name, address, created_at)
VALUES ('00000000-0000-0000-0000-000000000002', 'Burger House', 'Astana, Mangilik El 55', now());

INSERT INTO menu_items (restaurant_id, name, description, price, stock, available)
VALUES ((SELECT id FROM restaurants WHERE name = 'Burger House'), 'Classic Burger', 'Beef, cheese, salad', 5.00, 100, TRUE),
       ((SELECT id FROM restaurants WHERE name = 'Burger House'), 'Fries', 'Crispy potato fries', 2.50, 100, TRUE),
       ((SELECT id FROM restaurants WHERE name = 'Burger House'), 'Cola', '0.5 L', 1.00, 200, TRUE);
