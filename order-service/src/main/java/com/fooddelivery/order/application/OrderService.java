// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.order.application;

import com.fooddelivery.common.event.OrderCancelled;
import com.fooddelivery.common.event.OrderCreated;
import com.fooddelivery.common.event.OrderItemPayload;
import com.fooddelivery.common.security.CurrentUser;
import com.fooddelivery.common.web.CorrelationId;
import com.fooddelivery.order.domain.Order;
import com.fooddelivery.order.domain.OrderItem;
import com.fooddelivery.order.domain.OrderStatus;
import com.fooddelivery.order.persistence.OrderRepository;
import com.fooddelivery.order.persistence.OrderSpecifications;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository repository;
    private final ApplicationEventPublisher events;
    private final OrderPolicy policy;

    // Бизнес-метрики: видны в /actuator/prometheus как orders_placed_total и т.д.
    // (не "orders.created": Prometheus срезает суффикс _created, он зарезервирован)
    private final Counter ordersCreated;
    private final Counter ordersCancelled;
    private final Counter ordersCompleted;

    /** Конструктор без проверок меню (юнит-тесты). */
    public OrderService(OrderRepository repository, ApplicationEventPublisher events, MeterRegistry meterRegistry) {
        this(repository, events, meterRegistry, OrderPolicy.NONE);
    }

    @Autowired
    public OrderService(OrderRepository repository, ApplicationEventPublisher events, MeterRegistry meterRegistry,
                        OrderPolicy policy) {
        this.repository = repository;
        this.events = events;
        this.policy = policy;
        this.ordersCreated = meterRegistry.counter("orders.placed");
        this.ordersCancelled = meterRegistry.counter("orders.cancelled");
        this.ordersCompleted = meterRegistry.counter("orders.completed");
    }

    /** Шаг 1 саги: заказ PENDING + событие OrderCreated для menu-service. */
    @Transactional
    public Order create(UUID customerId, CreateOrderCommand cmd) {
        policy.validate(cmd.restaurantId(), cmd.items()); // меню + бизнес-правила; при сбое меню — 503
        List<OrderItem> items = cmd.items().stream()
                .map(l -> new OrderItem(l.menuItemId(), l.name(), l.unitPrice(), l.quantity()))
                .toList();
        Order order = repository.save(Order.create(customerId, cmd.restaurantId(), items));

        OrderCreated event = OrderCreated.of(order.getId(), correlationId(order), order.getCustomerId(),
                order.getRestaurantId(), order.getTotalAmount(),
                order.getItems().stream()
                        .map(i -> new OrderItemPayload(i.getMenuItemId(), i.getQuantity(), i.getUnitPrice()))
                        .toList());
        events.publishEvent(new OrderEventToPublish(event));
        ordersCreated.increment();
        return order;
    }

    @Transactional(readOnly = true)
    public Order get(UUID id, CurrentUser user) {
        Order order = repository.findWithItemsById(id).orElseThrow(() -> new OrderNotFoundException(id));
        if (!canView(order, user)) {
            throw new OrderNotFoundException(id); // чужой заказ → 404, как будто его нет
        }
        return order;
    }

    @Transactional(readOnly = true)
    public Page<Order> customerOrders(UUID customerId, Pageable pageable) {
        return repository.findByCustomerId(customerId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<Order> restaurantOrders(UUID ownerId, Pageable pageable) {
        return repository.findByRestaurantOwnerId(ownerId, pageable);
    }

    /** Поиск с фильтрами: клиент видит только свои заказы, владелец — заказы своих ресторанов, ADMIN — все. */
    @Transactional(readOnly = true)
    public Page<Order> search(CurrentUser user, OrderSearchCriteria criteria, Pageable pageable) {
        var spec = OrderSpecifications.matching(criteria);
        if (!user.isAdmin()) {
            spec = spec.and(user.hasRole(CurrentUser.RESTAURANT_OWNER)
                    ? OrderSpecifications.forRestaurantOwner(user.id())
                    : OrderSpecifications.forCustomer(user.id()));
        }
        return repository.findAll(spec, pageable);
    }

    /** Отменить может клиент (только свой заказ) или ADMIN. Компенсация: OrderCancelled → menu вернёт товар. */
    @Transactional
    public Order cancel(UUID id, CurrentUser user) {
        Order order = repository.findWithItemsById(id).orElseThrow(() -> new OrderNotFoundException(id));
        boolean allowed = user.isAdmin() || order.getCustomerId().equals(user.id());
        if (!allowed) {
            throw new OrderNotFoundException(id);
        }
        String reason = user.isAdmin() ? "Cancelled by admin" : "Cancelled by customer";
        order.cancel(reason); // статус проверяет сам домен: COMPLETED отменить нельзя → 409
        events.publishEvent(new OrderEventToPublish(OrderCancelled.of(order.getId(), correlationId(order), reason)));
        ordersCancelled.increment();
        return order;
    }

    /** Завершить может только владелец ресторана этого заказа или ADMIN. */
    @Transactional
    public Order complete(UUID id, CurrentUser user) {
        Order order = repository.findWithItemsById(id).orElseThrow(() -> new OrderNotFoundException(id));
        boolean allowed = user.isAdmin() || user.id().equals(order.getRestaurantOwnerId());
        if (!allowed) {
            throw new OrderNotFoundException(id);
        }
        order.complete(); // только из CONFIRMED, иначе 409
        ordersCompleted.increment();
        return order;
    }

    /** Шаг 2 саги (успех). Идемпотентно: повторная доставка того же события ничего не ломает. */
    @Transactional
    public void onStockReserved(UUID orderId, UUID restaurantOwnerId) {
        Order order = repository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
        if (order.getStatus() != OrderStatus.PENDING) {
            log.info("Ignoring StockReserved for order {} in status {}", orderId, order.getStatus());
            return;
        }
        order.confirm(restaurantOwnerId);
    }

    /** Шаг 2 саги (отказ): заказ отменяется с причиной от menu. */
    @Transactional
    public void onStockRejected(UUID orderId, String reason) {
        Order order = repository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
        if (order.getStatus() != OrderStatus.PENDING) {
            log.info("Ignoring StockRejected for order {} in status {}", orderId, order.getStatus());
            return;
        }
        order.cancel(reason);
        ordersCancelled.increment();
    }

    private static boolean canView(Order order, CurrentUser user) {
        return user.isAdmin()
                || order.getCustomerId().equals(user.id())
                || user.id().equals(order.getRestaurantOwnerId());
    }

    // X-Correlation-Id текущего HTTP-запроса уходит в событие → по нему видно цепочку в логах menu
    private static String correlationId(Order order) {
        String current = CorrelationId.current();
        return current != null ? current : order.getId().toString();
    }
}
