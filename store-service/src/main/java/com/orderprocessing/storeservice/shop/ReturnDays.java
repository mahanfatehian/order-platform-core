package com.orderprocessing.storeservice.shop;

/**
 * How many days after delivery a customer may request a return.
 * Zero means the shop does not take a return. Thirty is the longest window in this deployment.
 */
public final class ReturnDays {
    public static final int DEFAULT = 30;
    public static final int MAX = 30;

    private ReturnDays() {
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
}
