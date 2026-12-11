// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.identity.domain;

import com.fooddelivery.common.web.NotFoundException;

import java.util.UUID;

/**
 * Адреса нет СРЕДИ АДРЕСОВ ЭТОГО ПОЛЬЗОВАТЕЛЯ → HTTP 404.
 * Чужой адрес тоже даёт 404 (а не 403), чтобы не раскрывать, что такой адрес вообще существует.
 */
public class AddressNotFoundException extends NotFoundException {

    public AddressNotFoundException(UUID addressId) {
        super("Address not found: " + addressId);
    }
}
