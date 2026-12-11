// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.order.web;

import com.fooddelivery.common.security.CurrentUser;
import com.fooddelivery.common.web.PageResponse;
import com.fooddelivery.order.application.CreateOrderCommand;
import com.fooddelivery.order.application.OrderSearchCriteria;
import com.fooddelivery.order.application.OrderService;
import com.fooddelivery.order.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.format.annotation.DateTimeFormat;
import com.fooddelivery.order.web.dto.CreateOrderRequest;
import com.fooddelivery.order.web.dto.OrderResponse;
import com.fooddelivery.order.web.dto.OrderSummaryResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

/**
 * Роли проверяет @PreAuthorize (нет роли → 403).
 * "Свой/чужой заказ" проверяет OrderService (чужой → 404).
 */
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<OrderResponse> create(@AuthenticationPrincipal Jwt jwt,
                                                @Valid @RequestBody CreateOrderRequest req) {
        var cmd = new CreateOrderCommand(req.restaurantId(),
                req.items().stream()
                        .map(i -> new CreateOrderCommand.Line(i.menuItemId(), i.name(), i.unitPrice(), i.quantity()))
                        .toList());
        UUID customerId = CurrentUser.from(jwt).id();
        OrderResponse body = OrderResponse.from(service.create(customerId, cmd));
        return ResponseEntity.created(URI.create("/api/v1/orders/" + body.id())).body(body);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return OrderResponse.from(service.get(id, CurrentUser.from(jwt)));
    }

    /** Мои заказы (клиент). Пример: /api/v1/orders/my?page=0&size=10&sort=createdAt,desc */
    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public PageResponse<OrderSummaryResponse> myOrders(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(service.customerOrders(CurrentUser.from(jwt).id(), pageable),
                OrderSummaryResponse::from);
    }

    /** Заказы в мои рестораны (владелец). */
    @GetMapping("/incoming")
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public PageResponse<OrderSummaryResponse> incomingOrders(
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return PageResponse.from(service.restaurantOrders(CurrentUser.from(jwt).id(), pageable),
                OrderSummaryResponse::from);
    }

    /** Поиск: /api/v1/orders/search?status=CONFIRMED&restaurantId=1&from=2026-01-01T00:00:00Z&minTotal=10&page=0&size=10 */
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'RESTAURANT_OWNER', 'ADMIN')")
    public PageResponse<OrderSummaryResponse> search(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) Long restaurantId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(required = false) BigDecimal minTotal,
            @RequestParam(required = false) BigDecimal maxTotal,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        var criteria = new OrderSearchCriteria(status, restaurantId, from, to, minTotal, maxTotal);
        return PageResponse.from(service.search(CurrentUser.from(jwt), criteria, pageable),
                OrderSummaryResponse::from);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public OrderResponse cancel(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return OrderResponse.from(service.cancel(id, CurrentUser.from(jwt)));
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public OrderResponse complete(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID id) {
        return OrderResponse.from(service.complete(id, CurrentUser.from(jwt)));
    }
}
