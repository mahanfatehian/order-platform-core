package com.orderprocessing.storeservice.shop;

import java.util.Locale;

/**
 * The morning hour when the warehouse starts packing. It is not a price and it does not pack an order.
 */
public final class OpenHour {
    public static final int MIN = 7;
    public static final int MAX = 11;

    private OpenHour() {
    }

    public static int clean(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("An open hour needs an hour");
        }
        String trimmed = raw.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.contains("rial") || lower.contains("price") || lower.contains("toman")) {
            throw new IllegalArgumentException("An open hour is not a price");
        }
        if (!trimmed.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException("An open hour is a whole hour");
        }
        try {
            int hour = Integer.parseInt(trimmed);
            if (hour < MIN || hour > MAX) {
                throw new IllegalArgumentException("An open hour is from 7 to 11");
            }
            return hour;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("An open hour is a whole hour");
        }
    }

    public static boolean packs() {
        return false;
    }

    public static boolean affectsWallet() {
        return false;
    }
}
