# Order flow (saga)

Order creation is a **saga**: order-service and menu-service each commit their own local
transaction and talk only through Kafka. If a step fails, a compensating event undoes the previous one.

| Topic | Producer | Consumer | Events | Key |
|---|---|---|---|---|
| `order-events` | order-service | menu-service | `OrderCreated`, `OrderCancelled` | orderId |
| `stock-events` | menu-service | order-service | `StockReserved`, `StockRejected` | orderId |
| `order-events.DLT`, `stock-events.DLT` | error handler | (manual inspection) | messages that failed 3 times | same partition |

The key is always the `orderId`, so all events of one order sit in one partition and are read in order.
Every event carries `eventId`, `eventType`, `occurredAt`, `correlationId`, `orderId`.
`correlationId` is the `X-Correlation-Id` of the original HTTP request, so one grep follows the whole chain in the logs.

## Order status

```mermaid
stateDiagram-v2
    [*] --> PENDING: POST /orders
    PENDING --> CONFIRMED: StockReserved
    PENDING --> CANCELLED: StockRejected / cancel
    CONFIRMED --> COMPLETED: owner or admin completes
    CONFIRMED --> CANCELLED: cancel (compensation)
    COMPLETED --> [*]
    CANCELLED --> [*]
```
The domain (`OrderStatus`, `Order`) rejects any other transition with HTTP 409.

## Happy path

```mermaid
sequenceDiagram
    actor C as Customer
    participant O as order-service
    participant K as Kafka
    participant M as menu-service
    C->>O: POST /api/v1/orders (JWT)
    O->>O: save Order = PENDING (DB commit)
    O->>K: order-events: OrderCreated (key=orderId)
    O-->>C: 201 Created, status PENDING
    K->>M: OrderCreated
    M->>M: reserve stock (DB commit)
    M->>K: stock-events: StockReserved (+ restaurantOwnerId)
    K->>O: StockReserved
    O->>O: Order = CONFIRMED
    C->>O: GET /api/v1/orders/{id}
    O-->>C: status CONFIRMED
```
`OrderCreated` is sent only after the DB transaction commits, so menu never sees an order that was rolled back.

## Failure path 1: not enough stock

```mermaid
sequenceDiagram
    actor C as Customer
    participant O as order-service
    participant K as Kafka
    participant M as menu-service
    C->>O: POST /api/v1/orders
    O->>K: OrderCreated
    O-->>C: 201, PENDING
    K->>M: OrderCreated
    M->>M: stock or price check fails
    M->>K: stock-events: StockRejected (reason)
    K->>O: StockRejected
    O->>O: Order = CANCELLED (cancelReason = reason)
    C->>O: GET /api/v1/orders/{id}
    O-->>C: status CANCELLED
```

## Failure path 2: cancel after confirmation (compensation)

```mermaid
sequenceDiagram
    actor C as Customer
    participant O as order-service
    participant K as Kafka
    participant M as menu-service
    C->>O: POST /api/v1/orders/{id}/cancel
    O->>O: CONFIRMED -> CANCELLED
    O->>K: order-events: OrderCancelled
    K->>M: OrderCancelled
    M->>M: return reserved stock
```
Cancelling a COMPLETED order returns 409.

## Error handling in consumers

```mermaid
flowchart LR
    A[message] --> B{handler ok?}
    B -- yes --> C[commit offset]
    B -- no --> D[retry, 1 s pause, 2 retries]
    D --> B
    D -- still failing --> E["topic.DLT, same partition"]
    E --> C
```
A malformed JSON is wrapped by `ErrorHandlingDeserializer` and goes straight to the same path, so one broken message never blocks the queue.
Handlers are idempotent: a redelivered event for an order that is no longer PENDING is ignored.

### Demo: a broken message goes to the DLT
Start the stack, then send a non-JSON value to `stock-events` (adjust the compose service name if yours differs):
```powershell
"not-json" | docker compose exec -T kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server localhost:9092 --topic stock-events
```
After about 2 seconds, read the dead-letter topic:
```powershell
docker compose exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic stock-events.DLT --from-beginning --max-messages 1
```

### Demo: the failure scenario on demand
Order more than the stock: the seeded Classic Burger has 100 in stock. Order A takes 2 and gets them back when it is cancelled, then order B takes 1 and is completed, so the stock is 99 and an order for 100 (order C) is rejected by menu and ends CANCELLED with a cancelReason. See steps 12–13 in `http/order-demo.http`.
An unknown dish, a dish from another restaurant, or a total below the minimum is stopped earlier by order-service itself (HTTP 422) and creates no order. A wrong price is rejected by menu (StockRejected).

## Metrics and health
- `GET /actuator/health/liveness` and `/readiness` (probes are enabled in application.yaml).
- `GET /actuator/prometheus`: business counters `orders_placed_total`, `orders_cancelled_total`, `orders_completed_total`.
