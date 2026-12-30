package com.orderprocessing.storeservice.shop;

import java.util.Locale;

/**
 * A product weight is grams. It is not a price and it does not change stock.
 */
public final class ProductWeight {
    public static final int MIN = 1;
    public static final int MAX = 25000;

    private ProductWeight() {
    }

    public static int clean(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("A product weight needs a number of grams");
        }
        String trimmed = raw.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.contains("rial") || lower.contains("price") || lower.contains("toman")) {
            throw new IllegalArgumentException("A product weight is not a price");
        }
        if (!trimmed.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException("A product weight is a whole number of grams");
        }
        try {
            int grams = Integer.parseInt(trimmed);
            if (grams < MIN || grams > MAX) {
                throw new IllegalArgumentException("A product weight is from 1 to 25000 grams");
            }
            return grams;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("A product weight is a whole number of grams");
        }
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
