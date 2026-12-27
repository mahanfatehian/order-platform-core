package com.orderprocessing.storeservice.shop;

import java.math.BigDecimal;

/**
 * A price change is a journal note. Reading or recording it does not change stock or an order.
 */
public final class PriceChangeNote {
    private PriceChangeNote() {
    }

    public static boolean changed(BigDecimal previous, BigDecimal next) {
        if (next == null) {
            return false;
        }
        if (previous == null) {
            return true;
        }
        return previous.compareTo(next) != 0;
    }

    public static boolean affectsStock() {
        return false;
    }
}
