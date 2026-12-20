package com.orderprocessing.webui.shop;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;

/**
 * Reads the shop's saved open days. The store service writes the same MON,TUE tokens.
 */
public final class ShopDay {
    public static final ZoneId TEHRAN = ZoneId.of("Asia/Tehran");

    private ShopDay() {
    }

    public static boolean openOn(String stored, DayOfWeek day) {
        if (day == null) {
            return false;
        }
        if (stored == null) {
            return true;
        }
        String trimmed = stored.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        return trimmed.toUpperCase().contains(token(day));
    }

    public static boolean openToday(String stored) {
        return openOn(stored, LocalDate.now(TEHRAN).getDayOfWeek());
    }

    private static String token(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> "MON";
            case TUESDAY -> "TUE";
            case WEDNESDAY -> "WED";
            case THURSDAY -> "THU";
            case FRIDAY -> "FRI";
            case SATURDAY -> "SAT";
            case SUNDAY -> "SUN";
        };
    }
}
