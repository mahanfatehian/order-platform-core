package com.orderprocessing.storeservice.shop;

/**
 * How many units of one product one order may contain. Zero means no cap.
 */
public final class LineCap {
    public static final int MAX = 100;

    private LineCap() {
    }

    public static int clean(Integer units) {
        if (units == null) {
            return 0;
        }
        if (units < 0 || units > MAX) {
            throw new IllegalArgumentException("Line cap must be between 0 and 100");
        }
        return units;
    }

    public static boolean over(int quantity, int cap) {
        int limit = clean(cap);
        return limit > 0 && quantity > limit;
    }
}
