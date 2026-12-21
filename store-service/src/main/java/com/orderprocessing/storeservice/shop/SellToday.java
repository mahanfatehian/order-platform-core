package com.orderprocessing.storeservice.shop;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Whether the shop can take a new order on this date. A closed day does not charge.
 */
public final class SellToday {
    private SellToday() {
    }

    public static boolean canTakeOrder(String openDays, LocalDate today, int picturedProducts) {
        if (picturedProducts < 1 || today == null) {
            return false;
        }
        return ShopHours.openToday(openDays, today);
    }

    public static DayOfWeek nextDay(String openDays, LocalDate today) {
        if (canTakeOrder(openDays, today, 1)) {
            return null;
        }
        return ShopHours.nextOpenDay(openDays, today);
    }
}
