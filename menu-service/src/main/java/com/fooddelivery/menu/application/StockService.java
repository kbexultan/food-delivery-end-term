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
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private static final Logger log = LoggerFactory.getLogger(StockService.class);

    private final RestaurantRepository restaurants;
    private final MenuItemRepository menuItems;
    private final StockReservationRepository reservations;
    private final ApplicationEventPublisher events;

    public StockService(RestaurantRepository restaurants, MenuItemRepository menuItems,
                        StockReservationRepository reservations, ApplicationEventPublisher events) {
        this.restaurants = restaurants;
        this.menuItems = menuItems;
        this.reservations = reservations;
        this.events = events;
    }

    @Transactional
    public void reserve(OrderCreated order) {
        if (reservations.existsById(order.orderId())) {
            log.info("Order {} already processed, skipping", order.orderId());
            return;
        }

        Optional<Restaurant> restaurant = restaurants.findById(order.restaurantId());
        if (restaurant.isEmpty()) {
            reject(order, "Restaurant " + order.restaurantId() + " not found");
            return;
        }

        Map<Long, MenuItem> byId = menuItems.findAllById(
                        order.items().stream().map(OrderItemPayload::menuItemId).toList())
                .stream().collect(Collectors.toMap(MenuItem::getId, Function.identity()));

        Map<Long, Integer> totalQty = order.items().stream()
                .collect(Collectors.groupingBy(OrderItemPayload::menuItemId,
                        Collectors.summingInt(OrderItemPayload::quantity)));

        for (OrderItemPayload line : order.items()) {
            MenuItem item = byId.get(line.menuItemId());
            if (item == null || !item.getRestaurantId().equals(order.restaurantId())) {
                reject(order, "Menu item " + line.menuItemId() + " not found in restaurant " + order.restaurantId());
                return;
            }
            if (!item.canReserve(totalQty.get(line.menuItemId()), line.unitPrice())) {
                reject(order, "Item '" + item.getName() + "' is unavailable, out of stock or price has changed");
                return;
            }
        }

        for (OrderItemPayload line : order.items()) {
            byId.get(line.menuItemId()).reserve(line.quantity());
        }
        List<ReservedItem> reserved = order.items().stream()
                .map(line -> new ReservedItem(line.menuItemId(), line.quantity()))
                .toList();
        reservations.save(StockReservation.reserved(order.orderId(), reserved));

        UUID ownerId = restaurant.get().getOwnerId();
        events.publishEvent(new StockEventToPublish(StockReserved.of(order.orderId(), order.correlationId(), ownerId)));
        log.info("Stock reserved for order {}", order.orderId());
    }

    @Transactional
    public void release(OrderCancelled cancelled) {
        Optional<StockReservation> found = reservations.findById(cancelled.orderId());
        if (found.isEmpty() || found.get().getStatus() != ReservationStatus.RESERVED) {
            log.info("Nothing to release for order {}", cancelled.orderId());
            return;
        }
        StockReservation reservation = found.get();
        for (ReservedItem line : reservation.getItems()) {
            menuItems.findById(line.getMenuItemId()).ifPresent(item -> item.release(line.getQuantity()));
        }
        reservation.markReleased();
        log.info("Stock released for cancelled order {}", cancelled.orderId());
    }

    private void reject(OrderCreated order, String reason) {
        reservations.save(StockReservation.rejected(order.orderId()));
        events.publishEvent(new StockEventToPublish(StockRejected.of(order.orderId(), order.correlationId(), reason)));
        log.info("Stock rejected for order {}: {}", order.orderId(), reason);
    }
}
