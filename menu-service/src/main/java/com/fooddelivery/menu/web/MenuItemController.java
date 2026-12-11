// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.web;

import com.fooddelivery.common.security.CurrentUser;
import com.fooddelivery.menu.application.MenuItemService;
import com.fooddelivery.menu.application.MenuItemService.MenuItemData;
import com.fooddelivery.menu.web.dto.MenuItemRequest;
import com.fooddelivery.menu.web.dto.MenuItemResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/restaurants/{restaurantId}/menu")
public class MenuItemController {

    private final MenuItemService service;

    public MenuItemController(MenuItemService service) {
        this.service = service;
    }

    @GetMapping
    public List<MenuItemResponse> menu(@PathVariable Long restaurantId) {
        return service.menu(restaurantId).stream().map(MenuItemResponse::from).toList();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<MenuItemResponse> add(@AuthenticationPrincipal Jwt jwt, @PathVariable Long restaurantId,
                                                @Valid @RequestBody MenuItemRequest req) {
        MenuItemResponse body = MenuItemResponse.from(service.add(restaurantId, CurrentUser.from(jwt), toData(req)));
        return ResponseEntity.created(URI.create("/api/v1/restaurants/" + restaurantId + "/menu/" + body.id()))
                .body(body);
    }

    @PutMapping("/{itemId}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public MenuItemResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long restaurantId,
                                   @PathVariable Long itemId, @Valid @RequestBody MenuItemRequest req) {
        return MenuItemResponse.from(service.update(restaurantId, itemId, CurrentUser.from(jwt), toData(req)));
    }

    @DeleteMapping("/{itemId}")
    @PreAuthorize("hasAnyRole('RESTAURANT_OWNER', 'ADMIN')")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long restaurantId,
                                       @PathVariable Long itemId) {
        service.delete(restaurantId, itemId, CurrentUser.from(jwt));
        return ResponseEntity.noContent().build();
    }

    private static MenuItemData toData(MenuItemRequest req) {
        return new MenuItemData(req.name(), req.description(), req.price(), req.stock(), req.available());
    }
}
