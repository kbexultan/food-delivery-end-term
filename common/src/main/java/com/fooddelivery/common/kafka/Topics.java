// Ответственный по плану: Temirbek. Написал: Temirbek (PR #9), доработал Bexultan.
package com.fooddelivery.common.kafka;

/**
 * Имена топиков.
 * order-events: order → menu (OrderCreated, OrderCancelled)
 * stock-events: menu → order (StockReserved, StockRejected)
 * *.DLT: сюда попадают сообщения, которые не удалось обработать после повторов (Dead Letter Topic).
 */
public final class Topics {
    public static final String ORDER_EVENTS = "order-events";
    public static final String STOCK_EVENTS = "stock-events";
    public static final String DLT_SUFFIX = ".DLT";
    public static final String ORDER_EVENTS_DLT = ORDER_EVENTS + DLT_SUFFIX;
    public static final String STOCK_EVENTS_DLT = STOCK_EVENTS + DLT_SUFFIX;

    private Topics() {
    }
}
