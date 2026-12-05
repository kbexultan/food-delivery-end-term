package com.fooddelivery.identity.domain;

/**
 * Роли пользователей системы.
 * В БД хранится как строка (EnumType.STRING), в JWT — claim "role".
 */
public enum Role {
    CUSTOMER,
    RESTAURANT_OWNER,
    ADMIN
}
