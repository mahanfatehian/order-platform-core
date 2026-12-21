package com.orderprocessing.storeservice.shop;

import java.time.DayOfWeek;

/**
 * The English name of a shop day. Used on the public shelf. Not a ranking.
 */
public final class DayName {
    private DayName() {
    }

    public static String of(DayOfWeek day) {
        if (day == null) {
            return "";
        }
        String lower = day.name().toLowerCase();
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
