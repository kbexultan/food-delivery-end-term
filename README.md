# Food Delivery — микросервисы на Spring Boot

Учебный проект (end term): доставка еды из 4 приложений и общего модуля.
Java 21, Spring Boot 3.5, Spring Cloud Gateway, Spring Security (JWT), JPA + Flyway, PostgreSQL, Kafka, Docker Compose.

```
                 ┌──────────────────────────── JWT (HS256) ───────────────────────────┐
 client ──HTTP──► gateway :8080 ──► identity-service :8081  (пользователи, адреса, логин) ─► Postgres db "identity"
                  (проверка JWT,  ├─► order-service    :8082  (заказы)                      ─► Postgres db "orders"
                   CORS, routes,  └─► menu-service     :8083  (рестораны, меню, склад)      ─► Postgres db "menu"
                   correlation id)        │      ▲
                                          ▼      │   Kafka: order-events / stock-events (+ .DLT)
                                    OrderCreated ─┘ StockReserved / StockRejected / OrderCancelled
```

| Модуль | Что внутри |
|---|---|
| `common` | общий код: security (JwtDecoder, роли, `CurrentUser`, 401/403), web (ProblemDetail-обработчик, correlation id, `PageResponse`), Kafka-события и топики + DLT; **test-jar** с Testcontainers-базами и хелперами для тестов |
| `gateway` | единая точка входа: маршруты, проверка JWT, CORS, `X-Correlation-Id`, общий Swagger UI |
| `identity-service` | регистрация/логин (выдаёт JWT), профиль, адреса (до 5, ровно один default), поиск пользователей для ADMIN |
| `order-service` | заказы и сага: PENDING → CONFIRMED / CANCELLED → COMPLETED, метрики заказов |
| `menu-service` | рестораны, меню, остатки на складе; резервирует товар по событию заказа и возвращает его при отмене |

## Запуск

Нужны Docker и JDK 21.

```bash
cp .env.example .env        # и поменять пароли и JWT_SECRET (openssl rand -base64 48)
docker compose up --build   # Postgres, Kafka, 4 сервиса
```

* API: http://localhost:8080 (через gateway)
* Swagger UI всех сервисов: http://localhost:8080/swagger-ui.html (справа вверху выбор сервиса; кнопка **Authorize**, туда вставить `accessToken`)
* Метрики: http://localhost:8082/actuator/prometheus (`orders_placed_total`, `orders_completed_total`, `orders_cancelled_total`)

Запуск из IDE: `docker compose up postgres kafka`, затем сервисы с переменными из `.env`
(профиль `dev` у identity включается по умолчанию).

### Тесты

```bash
./mvnw verify
```

Unit-тесты (Mockito), web-тесты (`@WebMvcTest`: 400/401/403/404) и интеграционные тесты на настоящих
PostgreSQL и Kafka (Testcontainers). **Интеграционным тестам нужен запущенный Docker**; без него они пропускаются, а не падают.

## Демо-пользователи

Создаются миграцией `identity-service/.../V2__seed_demo_users.sql` (пароли только для локальной демонстрации):

| Email | Пароль | Роль |
|---|---|---|
| `admin@food.local` | `Admin123!` | ADMIN |
| `owner@food.local` | `Owner123!` | RESTAURANT_OWNER (владелец ресторана «Burger House», id 1) |
| `customer@food.local` | `Customer123!` | CUSTOMER (есть адрес по умолчанию) |

Меню «Burger House» (сид menu-service): `1` Classic Burger 5.00, `2` Fries 2.50, `3` Cola 1.00.

### Сценарий через curl

```bash
# 1. Логин клиента → токен
TOKEN=$(curl -s -X POST localhost:8080/api/v1/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"customer@food.local","password":"Customer123!"}' | jq -r .accessToken)

# 2. Меню ресторана
curl -s localhost:8080/api/v1/restaurants/1/menu -H "Authorization: Bearer $TOKEN"

# 3. Заказ → 201, статус PENDING; через секунду CONFIRMED (сага через Kafka)
curl -s -X POST localhost:8080/api/v1/orders -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -H 'X-Correlation-Id: demo-1' \
  -d '{"restaurantId":1,"items":[{"menuItemId":1,"name":"Classic Burger","unitPrice":5.00,"quantity":2}]}'

# 4. Владелец завершает заказ: POST /api/v1/orders/{id}/complete с токеном owner@food.local
# 5. Логи всей цепочки по одному id:  docker compose logs | grep demo-1
```

## Сага заказа

1. `POST /api/v1/orders` → заказ **PENDING**, после коммита в Kafka уходит `OrderCreated` (ключ = orderId, порядок событий одного заказа сохраняется).
2. menu-service проверяет **все** позиции (есть в этом ресторане, доступна, хватает на складе, **цена совпадает с меню**), затем:
   * всё ок → списывает остатки → `StockReserved` (+ id владельца ресторана) → заказ **CONFIRMED**;
   * иначе ничего не списывает → `StockRejected` с причиной → заказ **CANCELLED**.
3. Отмена клиентом → `OrderCancelled` → menu возвращает зарезервированный товар (компенсация).
4. Владелец ресторана завершает заказ → **COMPLETED**.

Надёжность: обработчики идемпотентны (повторная доставка ничего не ломает); ошибка обработки → 2 повтора → `*.DLT`
(Dead Letter Topic); битый JSON не «вешает» консьюмер (`ErrorHandlingDeserializer`).

## Документация

* [docs/security.md](docs/security.md): как устроена безопасность, матрица «роль × эндпоинт», 401/403/404
* [docs/adr/0001-jwt-hs256-vs-rs256.md](docs/adr/0001-jwt-hs256-vs-rs256.md): почему HS256
* `.env.example`: все переменные окружения (секретов в репозитории нет)

## Авторство

| Кто | Что |
|---|---|
| Temirbek | PR #9 `feature/order-create`: первая версия order-service — `Order`, `OrderItem`, `OrderStatus` (переходы статусов), `OrderService`, `OrderController`, публикация `OrderCreated` после коммита и консьюмер `StockReserved/StockRejected`, миграция `V1__create_orders.sql`, `OrderTest`, Kafka-события и топики в common. Ревью и мерж PR #7 и #8. |
| Bexultan | всё остальное: identity-service и вся безопасность (JWT, gateway, security во всех сервисах), common (ошибки, correlation id, test-jar), menu-service, gateway routes и Swagger, Docker/compose, доработка order-service (customer из JWT, проверки владельца, отмена/завершение, списки, DLT, метрики, интеграционные тесты), документация |
