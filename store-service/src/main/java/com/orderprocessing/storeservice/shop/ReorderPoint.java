package com.orderprocessing.storeservice.shop;

import java.util.Locale;

/**
 * A reorder point is how many available units should prompt a reorder. It is not a price.
 */
public final class ReorderPoint {
    public static final int MIN = 1;
    public static final int MAX = 30;

    private ReorderPoint() {
    }

    public static int clean(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("A reorder point needs a number of units");
        }
        String trimmed = raw.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.contains("rial") || lower.contains("price") || lower.contains("toman")) {
            throw new IllegalArgumentException("A reorder point is not a price");
        }
        if (!trimmed.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException("A reorder point is a whole number of units");
        }
        try {
            int units = Integer.parseInt(trimmed);
            if (units < MIN || units > MAX) {
                throw new IllegalArgumentException("A reorder point is from 1 to 30 units");
            }
            return units;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("A reorder point is a whole number of units");
        }
    }

    public static boolean shortOf(int available, int units) {
        return available <= units;
    }

    public static boolean changesQuantity() {
        return false;
    }
}
