package com.fooddelivery.identity.domain;

import com.fooddelivery.common.web.ConflictException;

public class AddressLimitExceededException extends ConflictException {

    public AddressLimitExceededException(int maxAddresses) {
        super("User cannot have more than " + maxAddresses + " addresses");
    }
}
