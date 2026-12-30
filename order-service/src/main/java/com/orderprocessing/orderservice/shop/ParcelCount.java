package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;

/**
 * How many parcels a packaged order was split into. Recording the count does not ship or charge.
 */
public final class ParcelCount {
    public static final int MIN = 1;
    public static final int MAX = 4;

    private ParcelCount() {
    }

    public static int clean(Integer pieces) {
        if (pieces == null) {
            throw new IllegalArgumentException("A parcel count needs a number of pieces");
        }
        if (pieces < MIN || pieces > MAX) {
            throw new IllegalArgumentException("A parcel count is from 1 to 4 pieces");
        }
        return pieces;
    }

    public static boolean canStore(Order.Status status) {
        return status == Order.Status.PACKAGED;
    }

    public static boolean ships() {
        return false;
    }

    public static boolean affectsWallet() {
        return false;
    }
}
