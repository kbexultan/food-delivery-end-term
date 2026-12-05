package com.fooddelivery.identity.web.dto;

import java.util.UUID;

/** Адрес в ответах API. */
public record AddressResponse(
        UUID id,
        String label,
        String city,
        String street,
        String building,
        String apartment,
        boolean isDefault) {
}
