// Ответственный по плану: Bexultan. Написал: Bexultan.
package com.fooddelivery.identity.domain;

import com.fooddelivery.common.web.ConflictException;

/** У пользователя уже максимум адресов → HTTP 409 (конфликт с текущим состоянием). */
public class AddressLimitExceededException extends ConflictException {

    public AddressLimitExceededException(int maxAddresses) {
        super("User cannot have more than " + maxAddresses + " addresses");
    }
}
