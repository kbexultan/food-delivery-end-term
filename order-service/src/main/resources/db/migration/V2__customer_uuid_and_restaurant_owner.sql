-- customer_id теперь UUID: это id пользователя из identity-service (claim sub в JWT).
-- V1 уже мог быть применён, поэтому меняем схему новой миграцией, а не правкой V1.
-- Таблица пока пустая (сервис ещё не выкатывался), поэтому просто пересоздаём колонку.
DROP INDEX IF EXISTS idx_orders_customer;
ALTER TABLE orders DROP COLUMN customer_id;
ALTER TABLE orders ADD COLUMN customer_id UUID NOT NULL;
CREATE INDEX idx_orders_customer ON orders (customer_id);

-- Владелец ресторана (приходит из menu-service в StockReserved). Нужен для проверки:
-- завершить заказ может только владелец своего ресторана.
ALTER TABLE orders ADD COLUMN restaurant_owner_id UUID;
CREATE INDEX idx_orders_restaurant_owner ON orders (restaurant_owner_id);
