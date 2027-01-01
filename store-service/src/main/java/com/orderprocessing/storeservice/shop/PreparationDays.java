package com.orderprocessing.storeservice.shop;

import java.util.Locale;

/**
 * How many days the warehouse needs before a product can leave.
 * Zero means no preparation is promised. It is not a price.
 */
public final class PreparationDays {
    public static final int MIN = 0;
    public static final int MAX = 14;

    private PreparationDays() {
    }

    public static int clean(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Preparation days need a number");
        }
        String trimmed = raw.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.contains("rial") || lower.contains("price") || lower.contains("toman")) {
            throw new IllegalArgumentException("Preparation days are not a price");
        }
        if (!trimmed.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException("Preparation days are a whole number");
        }
        try {
            int days = Integer.parseInt(trimmed);
            if (days < MIN || days > MAX) {
                throw new IllegalArgumentException("Preparation days are from 0 to 14");
            }
            return days;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Preparation days are a whole number");
        }
    }

    public static boolean promised(int days) {
        return days > 0;
    }

    public static boolean shown(boolean active) {
        return active;
    }

    public static boolean changesPrice() {
        return false;
    }

    public static boolean changesStock() {
        return false;
    }
}
