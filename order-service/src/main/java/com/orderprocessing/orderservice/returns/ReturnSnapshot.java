package com.orderprocessing.orderservice.returns;

/**
 * The return window copied onto an order. A missing value stays at 30 days.
 * Zero means this order does not take a return. A later shop edit is not read here.
 */
public final class ReturnSnapshot {
    public static final int DEFAULT = 30;
    public static final int MAX = 30;

    private ReturnSnapshot() {
    }

    public static int clean(Integer days) {
        if (days == null) {
            return DEFAULT;
        }
        if (days < 0 || days > MAX) {
            throw new IllegalArgumentException("Return days must be between 0 and 30");
        }
        return days;
    }

    public static boolean takesReturn(int days) {
        return clean(days) > 0;
    }
}
