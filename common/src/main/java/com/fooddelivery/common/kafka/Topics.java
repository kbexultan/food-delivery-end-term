package com.fooddelivery.common.kafka;

public final class Topics {
    public static final String ORDER_EVENTS = "order-events";
    public static final String STOCK_EVENTS = "stock-events";
    public static final String DLT_SUFFIX = ".DLT";
    public static final String ORDER_EVENTS_DLT = ORDER_EVENTS + DLT_SUFFIX;
    public static final String STOCK_EVENTS_DLT = STOCK_EVENTS + DLT_SUFFIX;

    private Topics() {
    }
}
