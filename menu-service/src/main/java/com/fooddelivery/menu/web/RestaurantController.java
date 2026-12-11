// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.web;

import com.fooddelivery.common.security.CurrentUser;
import com.fooddelivery.common.web.PageResponse;
import com.fooddelivery.menu.application.RestaurantService;
import com.fooddelivery.menu.web.dto.RestaurantRequest;
import com.fooddelivery.menu.web.dto.RestaurantResponse;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/restaurants")
public class RestaurantController {

    private final RestaurantService service;

    public RestaurantController(RestaurantService service) {
        this.service = service;
    }

    /** Смотреть рестораны может любой вошедший пользователь. */
    @GetMapping
    public PageResponse<RestaurantResponse> list(@PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return PageResponse.from(service.list(pageable), RestaurantResponse::from);
    }

    @GetMapping("/{id}")
    public RestaurantResponse get(@PathVariable Long id) {
        return RestaurantResponse.from(service.get(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('RESTAURANT_OWNER')")
    public ResponseEntity<RestaurantResponse> create(@AuthenticationPrincipal Jwt jwt,
                                                     @Valid @RequestBody RestaurantRequest req) {
        RestaurantResponse body = RestaurantResponse.from(
                service.create(CurrentUser.from(jwt), req.name(), req.address()));
        return ResponseEntity.created(URI.create("/api/v1/restaurants/" + body.id())).body(body);
    }

    /** Роль — здесь; "свой ли ресторан" — в RestaurantService.loadManaged (чужой → 403). */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public RestaurantResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                                     @Valid @RequestBody RestaurantRequest req) {
        return RestaurantResponse.from(service.update(id, CurrentUser.from(jwt), req.name(), req.address()));
    }
}
