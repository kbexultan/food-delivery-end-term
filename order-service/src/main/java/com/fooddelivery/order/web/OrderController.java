package com.fooddelivery.order.web;

import com.fooddelivery.order.application.CreateOrderCommand;
import com.fooddelivery.order.application.OrderService;
import com.fooddelivery.order.web.dto.CreateOrderRequest;
import com.fooddelivery.order.web.dto.OrderResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest req) {
        var cmd = new CreateOrderCommand(req.customerId(), req.restaurantId(),
                req.items().stream()
                        .map(i -> new CreateOrderCommand.Line(i.menuItemId(), i.name(), i.unitPrice(), i.quantity()))
                        .toList());
        OrderResponse body = OrderResponse.from(service.create(cmd));
        return ResponseEntity.created(URI.create("/api/v1/orders/" + body.id())).body(body);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable UUID id) {
        return OrderResponse.from(service.get(id));
    }
}
