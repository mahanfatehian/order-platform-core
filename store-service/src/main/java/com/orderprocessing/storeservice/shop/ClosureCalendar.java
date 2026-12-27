package com.orderprocessing.storeservice.shop;

import java.time.LocalDate;
import java.util.Set;

/**
 * Reads saved closure dates. A missing set or date is not a closure by the calendar itself.
 */
public final class ClosureCalendar {
    private ClosureCalendar() {
    }

    public static boolean closed(Set<LocalDate> dates, LocalDate today) {
        if (dates == null || today == null) {
            return false;
        }
        return dates.contains(today);
    }
}
