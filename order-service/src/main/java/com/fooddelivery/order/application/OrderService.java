package com.fooddelivery.order.application;

import com.fooddelivery.common.event.OrderCreated;
import com.fooddelivery.common.event.OrderItemPayload;
import com.fooddelivery.order.domain.Order;
import com.fooddelivery.order.domain.OrderItem;
import com.fooddelivery.order.persistence.OrderRepository;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository repository;
    private final ApplicationEventPublisher events;

    public OrderService(OrderRepository repository, ApplicationEventPublisher events) {
        this.repository = repository;
        this.events = events;
    }

    @Transactional
    public Order create(CreateOrderCommand cmd) {
        List<OrderItem> items = cmd.items().stream()
                .map(l -> new OrderItem(l.menuItemId(), l.name(), l.unitPrice(), l.quantity()))
                .toList();
        Order order = repository.save(Order.create(cmd.customerId(), cmd.restaurantId(), items));

        OrderCreated event = OrderCreated.of(order.getId(), order.getId(), order.getCustomerId(),
                order.getRestaurantId(), order.getTotalAmount(),
                order.getItems().stream()
                        .map(i -> new OrderItemPayload(i.getMenuItemId(), i.getQuantity()))
                        .toList());
        events.publishEvent(new OrderCreatedPublishEvent(event));
        return order;
    }

    @Transactional(readOnly = true)
    public Order get(UUID id) {
        return repository.findWithItemsById(id).orElseThrow(() -> new OrderNotFoundException(id));
    }

    /** Idempotent: a redelivered StockReserved for an already-handled order is ignored. */
    @Transactional
    public void onStockReserved(UUID orderId) {
        Order order = repository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
        if (order.getStatus() != com.fooddelivery.order.domain.OrderStatus.PENDING) {
            log.info("Ignoring StockReserved for order {} in status {}", orderId, order.getStatus());
            return;
        }
        order.confirm();
    }

    @Transactional
    public void onStockRejected(UUID orderId, String reason) {
        Order order = repository.findById(orderId).orElseThrow(() -> new OrderNotFoundException(orderId));
        if (order.getStatus() != com.fooddelivery.order.domain.OrderStatus.PENDING) {
            log.info("Ignoring StockRejected for order {} in status {}", orderId, order.getStatus());
            return;
        }
        order.cancel(reason);
    }
}
