// Ответственный по плану: Temirbek. Написал: Bexultan.
package com.fooddelivery.order.application;

import com.fooddelivery.common.event.OrderCancelled;
import com.fooddelivery.common.event.OrderCreated;
import com.fooddelivery.common.security.CurrentUser;
import com.fooddelivery.order.domain.Order;
import com.fooddelivery.order.domain.OrderItem;
import com.fooddelivery.order.domain.OrderStatus;
import com.fooddelivery.order.persistence.OrderRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Чистый unit-тест: репозиторий и публикатор событий — моки, без Spring и БД. */
class OrderServiceTest {

    private final UUID customerId = UUID.randomUUID();
    private final UUID ownerId = UUID.randomUUID();

    private OrderRepository repository;
    private ApplicationEventPublisher events;
    private SimpleMeterRegistry meters;
    private OrderService service;

    @BeforeEach
    void setUp() {
        repository = mock(OrderRepository.class);
        events = mock(ApplicationEventPublisher.class);
        meters = new SimpleMeterRegistry();
        service = new OrderService(repository, events, meters);
        when(repository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Order existingOrder() {
        Order order = Order.create(customerId, 10L,
                List.of(new OrderItem(1L, "Burger", new BigDecimal("5.00"), 2)));
        when(repository.findWithItemsById(order.getId())).thenReturn(Optional.of(order));
        when(repository.findById(order.getId())).thenReturn(Optional.of(order));
        return order;
    }

    private static CurrentUser user(UUID id, String role) {
        return new CurrentUser(id, role, "x@food.local");
    }

    @Test
    void createUsesCustomerFromTokenAndPublishesOrderCreated() {
        var cmd = new CreateOrderCommand(10L,
                List.of(new CreateOrderCommand.Line(1L, "Burger", new BigDecimal("5.00"), 2)));

        Order order = service.create(customerId, cmd);

        assertThat(order.getCustomerId()).isEqualTo(customerId);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        ArgumentCaptor<OrderEventToPublish> captor = ArgumentCaptor.forClass(OrderEventToPublish.class);
        verify(events).publishEvent(captor.capture());
        OrderCreated event = (OrderCreated) captor.getValue().event();
        assertThat(event.customerId()).isEqualTo(customerId);
        assertThat(event.items().get(0).unitPrice()).isEqualByComparingTo("5.00");
        assertThat(meters.counter("orders.placed").count()).isEqualTo(1.0);
    }

    @Test
    void otherCustomerGets404() {
        Order order = existingOrder();

        assertThatThrownBy(() -> service.get(order.getId(), user(UUID.randomUUID(), CurrentUser.CUSTOMER)))
                .isInstanceOf(OrderNotFoundException.class);
    }

    @Test
    void ownerCustomerAndAdminCanView() {
        Order order = existingOrder();
        order.confirm(ownerId);

        assertThat(service.get(order.getId(), user(customerId, CurrentUser.CUSTOMER))).isSameAs(order);
        assertThat(service.get(order.getId(), user(ownerId, CurrentUser.RESTAURANT_OWNER))).isSameAs(order);
        assertThat(service.get(order.getId(), user(UUID.randomUUID(), CurrentUser.ADMIN))).isSameAs(order);
    }

    @Test
    void customerCancelsOwnOrderAndCompensationEventIsPublished() {
        Order order = existingOrder();

        service.cancel(order.getId(), user(customerId, CurrentUser.CUSTOMER));

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        ArgumentCaptor<OrderEventToPublish> captor = ArgumentCaptor.forClass(OrderEventToPublish.class);
        verify(events).publishEvent(captor.capture());
        assertThat(captor.getValue().event()).isInstanceOf(OrderCancelled.class);
    }

    @Test
    void customerCannotCancelForeignOrder() {
        Order order = existingOrder();

        assertThatThrownBy(() -> service.cancel(order.getId(), user(UUID.randomUUID(), CurrentUser.CUSTOMER)))
                .isInstanceOf(OrderNotFoundException.class);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        verifyNoInteractions(events);
    }

    @Test
    void onlyOwnerOfThisRestaurantCanComplete() {
        Order order = existingOrder();
        order.confirm(ownerId);

        assertThatThrownBy(() -> service.complete(order.getId(), user(UUID.randomUUID(), CurrentUser.RESTAURANT_OWNER)))
                .isInstanceOf(OrderNotFoundException.class);

        service.complete(order.getId(), user(ownerId, CurrentUser.RESTAURANT_OWNER));
        assertThat(order.getStatus()).isEqualTo(OrderStatus.COMPLETED);
    }

    @Test
    void redeliveredStockReservedIsIgnored() {
        Order order = existingOrder();

        service.onStockReserved(order.getId(), ownerId);
        service.onStockReserved(order.getId(), UUID.randomUUID()); // повторная доставка

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CONFIRMED);
        assertThat(order.getRestaurantOwnerId()).isEqualTo(ownerId);
    }

    @Test
    void stockRejectedCancelsPendingOrder() {
        Order order = existingOrder();

        service.onStockRejected(order.getId(), "Not enough stock");

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(order.getCancelReason()).isEqualTo("Not enough stock");
    }
}
