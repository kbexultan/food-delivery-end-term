# Безопасность Food Delivery

## Как это работает (коротко)

1. Клиент логинится в **identity-service** (`POST /api/v1/auth/login`) и получает **JWT** (HS256, живёт 15 минут).
   В токене: `sub` (id пользователя, UUID), `role`, `email`, `iss`, `iat`, `exp`. Пароли хранятся только как **BCrypt**-хеш.
2. Клиент ходит только через **gateway** (`:8080`) с заголовком `Authorization: Bearer <token>`.
   Gateway проверяет подпись, срок и issuer токена: если что-то не так, сразу **401**, и запрос до сервисов не доходит.
3. Gateway передаёт запрос в сервис **вместе с тем же заголовком** `Authorization`.
   Каждый сервис **ещё раз** проверяет токен сам (defense in depth: сервис не доверяет сети и защищён, даже если к нему пришли в обход gateway).
4. Роль из claim `role` превращается в authority `ROLE_<role>` (`JwtRoleConverter` в common).
   Роли проверяет `@PreAuthorize` на методах контроллеров; нет роли → **403**.
5. «Свой / чужой ресурс» проверяется в application-слое по `CurrentUser.id()` (= `sub` из токена).
   **id пользователя никогда не берётся из тела запроса или URL**, только из токена.

Общий код безопасности лежит в `common/src/main/java/com/fooddelivery/common/security`:
`JwtProperties`, `CommonSecurityConfig` (JwtDecoder), `JwtRoleConverter`, `CurrentUser`, `SecurityErrorHandler` (401/403 в формате ProblemDetail), `SecurityPaths`.

## Роли

| Роль | Кто это | Как получить |
|---|---|---|
| `CUSTOMER` | клиент, делает заказы | регистрация |
| `RESTAURANT_OWNER` | владелец ресторана, ведёт меню и завершает заказы | регистрация |
| `ADMIN` | администратор | **только** сид-миграция (при регистрации роль ADMIN запрещена → 400) |

## Матрица «роль × эндпоинт»

Обозначения: ✅ можно · ❌ 403 · **own** — только свой ресурс (чужой → указанный код) · «—» без токена → 401.

### identity-service (`/api/v1/auth/**`, `/api/v1/users/**`)

| Метод и путь | Без токена | CUSTOMER | RESTAURANT_OWNER | ADMIN | Примечание |
|---|---|---|---|---|---|
| `POST /api/v1/auth/register` | ✅ | ✅ | ✅ | ✅ | 201 + Location; email занят → 409 |
| `POST /api/v1/auth/login` | ✅ | ✅ | ✅ | ✅ | неверный пароль/email → 401 (одно сообщение, не раскрываем, что именно неверно) |
| `GET /api/v1/users/me` | 401 | ✅ | ✅ | ✅ | id из токена |
| `PUT /api/v1/users/me` | 401 | ✅ | ✅ | ✅ | |
| `GET /api/v1/users?role=&email=&enabled=&page=&size=&sort=` | 401 | ❌ | ❌ | ✅ | проекция, без N+1; sort только по разрешённым полям |
| `GET /api/v1/users/{id}` | 401 | ❌ | ❌ | ✅ | |
| `GET /api/v1/users/me/addresses` | 401 | ✅ | ✅ | ✅ | только свои |
| `POST /api/v1/users/me/addresses` | 401 | ✅ | ✅ | ✅ | 201; больше 5 → 409 |
| `PUT /api/v1/users/me/addresses/{id}` | 401 | own (404) | own (404) | own (404) | |
| `DELETE /api/v1/users/me/addresses/{id}` | 401 | own (404) | own (404) | own (404) | 204 |
| `PATCH /api/v1/users/me/addresses/{id}/default` | 401 | own (404) | own (404) | own (404) | ровно один default |

### order-service (`/api/v1/orders/**`)

| Метод и путь | Без токена | CUSTOMER | RESTAURANT_OWNER | ADMIN | Примечание |
|---|---|---|---|---|---|
| `POST /api/v1/orders` | 401 | ✅ | ❌ | ❌ | customerId из токена; цену сверяет menu |
| `GET /api/v1/orders/{id}` | 401 | own (404) | own restaurant (404) | ✅ | |
| `GET /api/v1/orders/my` | 401 | ✅ | ❌ | ❌ | пагинация |
| `GET /api/v1/orders/incoming` | 401 | ❌ | ✅ | ❌ | заказы в мои рестораны |
| `POST /api/v1/orders/{id}/cancel` | 401 | own (404) | ❌ | ✅ | COMPLETED отменить нельзя → 409 |
| `POST /api/v1/orders/{id}/complete` | 401 | ❌ | own restaurant (404) | ✅ | только из CONFIRMED, иначе 409 |

### menu-service (`/api/v1/restaurants/**`)

| Метод и путь | Без токена | CUSTOMER | RESTAURANT_OWNER | ADMIN | Примечание |
|---|---|---|---|---|---|
| `GET /api/v1/restaurants` | 401 | ✅ | ✅ | ✅ | пагинация |
| `GET /api/v1/restaurants/{id}` | 401 | ✅ | ✅ | ✅ | |
| `POST /api/v1/restaurants` | 401 | ❌ | ✅ | ❌ | владелец = автор (id из токена) |
| `PUT /api/v1/restaurants/{id}` | 401 | ❌ | own (403) | ✅ | |
| `GET /api/v1/restaurants/{id}/menu` | 401 | ✅ | ✅ | ✅ | |
| `POST /api/v1/restaurants/{id}/menu` | 401 | ❌ | own (403) | ✅ | 201 |
| `PUT /api/v1/restaurants/{id}/menu/{itemId}` | 401 | ❌ | own (403) | ✅ | |
| `DELETE /api/v1/restaurants/{id}/menu/{itemId}` | 401 | ❌ | own (403) | ✅ | 204 |

### Публичные пути (без токена)

| Где | Пути |
|---|---|
| все сервисы (`SecurityPaths.PUBLIC`) | `/actuator/health/**`, `/actuator/prometheus`, `/v3/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html`, `/error` |
| identity | + `/api/v1/auth/**` |
| gateway | `/api/v1/auth/**`, `/actuator/health/**`, Swagger (`/swagger-ui/**`, `/webjars/**`, `/v3/api-docs/**`, `/api-docs/**`), любой `OPTIONS` (CORS preflight) |

## Почему иногда 404, а иногда 403

* **Чужой адрес, чужой заказ → 404.** Это личные данные: ответ 403 подтвердил бы, что ресурс с таким id существует. С 404 нельзя перебором узнать чужие id.
* **Чужой ресторан → 403.** Рестораны и так видны всем (`GET` открыт любому вошедшему), скрывать нечего; честнее сказать «нет прав».
* **Нет нужной роли → 403** (`@PreAuthorize`), **нет/плохой токен → 401** с заголовком `WWW-Authenticate: Bearer`.

Все ошибки возвращаются в формате **ProblemDetail** (RFC 7807, `application/problem+json`).

## Прочие меры

| Мера | Где |
|---|---|
| Секретов в репозитории нет: пароли БД, JWT-ключ, URL — только из переменных окружения; шаблон в `.env.example`, сам `.env` в `.gitignore` | все `application.yaml`, `docker-compose.yml` |
| В тестах ключ случайный при каждом запуске: `${random.value}${random.value}` | `src/test/resources/application-test.yaml` |
| JWT-ключ проверяется при старте: меньше 32 байт → приложение не стартует | `JwtProperties` |
| Stateless, без сессий; CSRF выключен (нет cookie, значит CSRF-атаке нечего использовать) | `SecurityConfig` каждого сервиса |
| CORS: разрешён один origin из `CORS_ALLOWED_ORIGIN`, а не `*` | `GatewaySecurityConfig` |
| BCrypt, пароль 8–72 символа (BCrypt учитывает только 72 байта) | `RegisterRequest`, `SecurityConfig` (identity) |
| Клиент не может подсунуть свою цену: menu сверяет цену и наличие, иначе `StockRejected` → заказ CANCELLED | `MenuItem.canReserve`, `StockService` |
| `?sort=` только по разрешённым полям (иначе 400), `size` максимум 100 | `UserService.search`, `spring.data.web.pageable.max-page-size` |
| Correlation id из заголовка принимается только `[A-Za-z0-9-]{1,64}`: защита от подделки строк в логах (log injection) | `CorrelationId.resolve` |
| Контейнеры запускаются не от root | `*/Dockerfile` (`USER app`) |
| Оптимистичные блокировки `@Version`: параллельные изменения → 409, а не потерянное обновление | `User`, `Order`, `MenuItem`, `Restaurant` |

Выбор HS256 вместо RS256 описан в [ADR 0001](adr/0001-jwt-hs256-vs-rs256.md).
