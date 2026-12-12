// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.application;

import com.fooddelivery.common.event.OrderCancelled;
import com.fooddelivery.common.event.OrderCreated;
import com.fooddelivery.common.event.OrderItemPayload;
import com.fooddelivery.common.event.StockRejected;
import com.fooddelivery.common.event.StockReserved;
import com.fooddelivery.menu.domain.MenuItem;
import com.fooddelivery.menu.domain.ReservationStatus;
import com.fooddelivery.menu.domain.ReservedItem;
import com.fooddelivery.menu.domain.Restaurant;
import com.fooddelivery.menu.domain.StockReservation;
import com.fooddelivery.menu.persistence.MenuItemRepository;
import com.fooddelivery.menu.persistence.RestaurantRepository;
import com.fooddelivery.menu.persistence.StockReservationRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class StockServiceTest {

    private final UUID ownerId = UUID.randomUUID();
    private final UUID orderId = UUID.randomUUID();

    private RestaurantRepository restaurants;
    private MenuItemRepository menuItems;
    private StockReservationRepository reservations;
    private ApplicationEventPublisher events;
    private StockService service;

    private MenuItem burger;
    private MenuItem cola;

    @BeforeEach
    void setUp() {
        restaurants = mock(RestaurantRepository.class);
        menuItems = mock(MenuItemRepository.class);
        reservations = mock(StockReservationRepository.class);
        events = mock(ApplicationEventPublisher.class);
        service = new StockService(restaurants, menuItems, reservations, events);

        when(restaurants.findById(1L)).thenReturn(Optional.of(new Restaurant(ownerId, "Burger House", "Astana")));
        burger = item(10L, "Burger", "5.00", 10);
        cola = item(11L, "Cola", "1.00", 1);
        when(menuItems.findAllById(any())).thenReturn(List.of(burger, cola));
    }

    // id обычно ставит БД; в unit-тесте проставляем сами
    private static MenuItem item(Long id, String name, String price, int stock) {
        MenuItem item = new MenuItem(1L, name, null, new BigDecimal(price), stock, true);
        ReflectionTestUtils.setField(item, "id", id);
        return item;
    }

    private OrderCreated order(int burgers, int colas, String burgerPrice) {
        return OrderCreated.of(orderId, "corr-1", UUID.randomUUID(), 1L, BigDecimal.TEN, List.of(
                new OrderItemPayload(10L, burgers, new BigDecimal(burgerPrice)),
                new OrderItemPayload(11L, colas, new BigDecimal("1.00"))));
    }

    private Object publishedEvent() {
        ArgumentCaptor<StockEventToPublish> captor = ArgumentCaptor.forClass(StockEventToPublish.class);
        verify(events).publishEvent(captor.capture());
        return captor.getValue().event();
    }

    @Test
    void reservesAllItemsAndRepliesWithRestaurantOwner() {
        service.reserve(order(2, 1, "5.00"));

        assertThat(burger.getStock()).isEqualTo(8);
        assertThat(cola.getStock()).isZero();
        StockReserved reply = (StockReserved) publishedEvent();
        assertThat(reply.restaurantOwnerId()).isEqualTo(ownerId);
        assertThat(reply.correlationId()).isEqualTo("corr-1");
        verify(reservations).save(any(StockReservation.class));
    }

    @Test
    void notEnoughOfOneItem_nothingIsReserved() {
        service.reserve(order(2, 5, "5.00")); // колы только 1

        assertThat(burger.getStock()).isEqualTo(10); // бургеры тоже не списаны: всё или ничего
        assertThat(publishedEvent()).isInstanceOf(StockRejected.class);
    }

    @Test
    void wrongPriceFromClientIsRejected() {
        service.reserve(order(1, 1, "0.01"));

        assertThat(burger.getStock()).isEqualTo(10);
        assertThat(((StockRejected) publishedEvent()).reason()).contains("price");
    }

    @Test
    void redeliveredOrderCreatedIsIgnored() {
        when(reservations.existsById(orderId)).thenReturn(true);

        service.reserve(order(2, 1, "5.00"));

        assertThat(burger.getStock()).isEqualTo(10);
        verifyNoInteractions(events);
    }

    @Test
    void cancelReturnsReservedStockOnce() {
        StockReservation reservation = StockReservation.reserved(orderId, List.of(new ReservedItem(10L, 3)));
        when(reservations.findById(orderId)).thenReturn(Optional.of(reservation));
        when(menuItems.findById(10L)).thenReturn(Optional.of(burger));

        OrderCancelled cancelled = OrderCancelled.of(orderId, "corr-1", "Cancelled by customer");
        service.release(cancelled);
        service.release(cancelled); // повторная доставка

        assertThat(burger.getStock()).isEqualTo(13); // вернули ровно один раз
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.RELEASED);
    }

    // Заказ, где одно блюдо записано двумя строками
    private OrderCreated sameBurgerTwice(int first, int second) {
        return OrderCreated.of(orderId, "corr-1", UUID.randomUUID(), 1L, BigDecimal.TEN, List.of(
                new OrderItemPayload(10L, first, new BigDecimal("5.00")),
                new OrderItemPayload(10L, second, new BigDecimal("5.00"))));
    }

    @Test
    void sameItemInTwoLines_sumAboveStock_isRejected() {
        service.reserve(sameBurgerTwice(6, 6)); // 12 > 10, хотя каждая строка по отдельности проходит

        assertThat(burger.getStock()).isEqualTo(10);
        assertThat(publishedEvent()).isInstanceOf(StockRejected.class);
    }

    @Test
    void sameItemInTwoLines_sumWithinStock_isReserved() {
        service.reserve(sameBurgerTwice(4, 6)); // 10 <= 10

        assertThat(burger.getStock()).isZero();
        assertThat(publishedEvent()).isInstanceOf(StockReserved.class);
    }

    @Test
    void cancelReturnsSumOfAllLinesOfSameItem() {
        StockReservation reservation = StockReservation.reserved(orderId,
                List.of(new ReservedItem(10L, 4), new ReservedItem(10L, 6)));
        when(reservations.findById(orderId)).thenReturn(Optional.of(reservation));
        when(menuItems.findById(10L)).thenReturn(Optional.of(burger));

        service.release(OrderCancelled.of(orderId, "corr-1", "Cancelled by customer"));

        assertThat(burger.getStock()).isEqualTo(20); // 10 + 4 + 6
    }
}
