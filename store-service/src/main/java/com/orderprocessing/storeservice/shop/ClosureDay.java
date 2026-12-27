package com.orderprocessing.storeservice.shop;

import java.time.LocalDate;

/**
 * A date on which the shop takes no orders. The reason is plain text, never a price.
 */
public final class ClosureDay {
    public static final int MAX_REASON = 80;

    private ClosureDay() {
    }

    public static String cleanReason(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("A closure needs a reason");
        }
        String cleaned = raw.trim().replaceAll("\s+", " ");
        if (cleaned.isEmpty()) {
            throw new IllegalArgumentException("A closure needs a reason");
        }
        if (cleaned.length() > MAX_REASON) {
            throw new IllegalArgumentException("A closure reason is at most 80 characters");
        }
        return cleaned;
    }

    public static LocalDate requireDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("A closure needs a date");
        }
        return date;
    }

    public static boolean affectsPrice() {
        return false;
    }
}
