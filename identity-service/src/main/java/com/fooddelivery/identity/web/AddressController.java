package com.fooddelivery.identity.web;

import com.fooddelivery.common.security.CurrentUser;
import com.fooddelivery.identity.application.AddressService;
import com.fooddelivery.identity.domain.Address;
import com.fooddelivery.identity.web.dto.AddressRequest;
import com.fooddelivery.identity.web.dto.AddressResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

/**
 * Адреса ТЕКУЩЕГО пользователя. id пользователя всегда берётся из токена, поэтому
 * работать можно только со своими адресами; чужой addressId даёт 404 (см. User.findAddress).
 */
@RestController
@RequestMapping("/api/v1/users/me/addresses")
public class AddressController {

    private final AddressService addressService;
    private final UserMapper userMapper;

    public AddressController(AddressService addressService, UserMapper userMapper) {
        this.addressService = addressService;
        this.userMapper = userMapper;
    }

    @GetMapping
    public List<AddressResponse> getAddresses(@AuthenticationPrincipal Jwt jwt) {
        return addressService.getAddresses(CurrentUser.from(jwt).id()).stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @PostMapping
    public ResponseEntity<AddressResponse> addAddress(@AuthenticationPrincipal Jwt jwt,
                                                      @Valid @RequestBody AddressRequest request) {
        Address address = addressService.addAddress(CurrentUser.from(jwt).id(),
                request.label(), request.city(), request.street(), request.building(), request.apartment());

        URI location = URI.create("/api/v1/users/me/addresses/" + address.getId());
        return ResponseEntity.created(location).body(userMapper.toResponse(address));
    }

    @PutMapping("/{addressId}")
    public AddressResponse updateAddress(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID addressId,
                                         @Valid @RequestBody AddressRequest request) {
        Address address = addressService.updateAddress(CurrentUser.from(jwt).id(), addressId,
                request.label(), request.city(), request.street(), request.building(), request.apartment());
        return userMapper.toResponse(address);
    }

    // 204 No Content: удалили, в ответе тела нет
    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID addressId) {
        addressService.deleteAddress(CurrentUser.from(jwt).id(), addressId);
        return ResponseEntity.noContent().build();
    }

    // PATCH: меняем только одно свойство адреса (флаг default), а не весь адрес
    @PatchMapping("/{addressId}/default")
    public AddressResponse makeDefault(@AuthenticationPrincipal Jwt jwt, @PathVariable UUID addressId) {
        return userMapper.toResponse(addressService.makeDefault(CurrentUser.from(jwt).id(), addressId));
    }
}
