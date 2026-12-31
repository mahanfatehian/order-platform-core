package com.orderprocessing.storeservice.shop;

import java.util.Locale;

/**
 * How many days a product is covered. Zero means no warranty is stated. It is not a price.
 */
public final class WarrantyDays {
    public static final int MIN = 0;
    public static final int MAX = 365;

    private WarrantyDays() {
    }

    public static int clean(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("Warranty days need a number");
        }
        String trimmed = raw.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.contains("rial") || lower.contains("price") || lower.contains("toman")) {
            throw new IllegalArgumentException("Warranty days are not a price");
        }
        if (!trimmed.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException("Warranty days are a whole number");
        }
        try {
            int days = Integer.parseInt(trimmed);
            if (days < MIN || days > MAX) {
                throw new IllegalArgumentException("Warranty days are from 0 to 365");
            }
            return days;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Warranty days are a whole number");
        }
    }

    public static boolean stated(int days) {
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
