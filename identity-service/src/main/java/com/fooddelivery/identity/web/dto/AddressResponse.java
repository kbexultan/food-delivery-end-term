package com.fooddelivery.identity.web.dto;

import java.util.UUID;

public record AddressResponse(
        UUID id,
        String label,
        String city,
        String street,
        String building,
        String apartment,
        boolean isDefault) {
}
