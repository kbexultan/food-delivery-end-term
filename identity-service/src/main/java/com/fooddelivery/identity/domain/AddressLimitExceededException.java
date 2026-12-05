package com.fooddelivery.identity.domain;

/** У пользователя уже максимум адресов → HTTP 409 (конфликт с текущим состоянием). */
public class AddressLimitExceededException extends RuntimeException {

    public AddressLimitExceededException(int maxAddresses) {
        super("User cannot have more than " + maxAddresses + " addresses");
    }
}
