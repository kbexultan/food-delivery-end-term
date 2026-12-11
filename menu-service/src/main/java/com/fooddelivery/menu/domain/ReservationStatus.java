// Ответственный по плану: Zhiger. Написал: Bexultan.
package com.fooddelivery.menu.domain;

public enum ReservationStatus {
    RESERVED,   // товар списан со склада под заказ
    REJECTED,   // зарезервировать не удалось (заказ отменён)
    RELEASED    // заказ отменили после резерва → товар вернули на склад
}
