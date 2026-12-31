package com.orderprocessing.storeservice.shop;

import java.util.Locale;

/**
 * The evening hour after which delivery should not knock. It is not a price and it does not ship.
 */
public final class QuietHour {
    public static final int MIN = 16;
    public static final int MAX = 21;

    private QuietHour() {
    }

    public static int clean(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("A quiet hour needs an hour");
        }
        String trimmed = raw.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.contains("rial") || lower.contains("price") || lower.contains("toman")) {
            throw new IllegalArgumentException("A quiet hour is not a price");
        }
        if (!trimmed.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException("A quiet hour is a whole hour");
        }
        try {
            int hour = Integer.parseInt(trimmed);
            if (hour < MIN || hour > MAX) {
                throw new IllegalArgumentException("A quiet hour is from 16 to 21");
            }
            return hour;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("A quiet hour is a whole hour");
        }
    }

    public static boolean ships() {
        return false;
    }

    public static boolean affectsWallet() {
        return false;
    }
}
