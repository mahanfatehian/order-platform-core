package com.orderprocessing.storeservice.shop;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * A shelf place is the bin a product sits in. It is not a price and it does not receive stock.
 */
public final class ShelfPlace {
    public static final int MAX_LENGTH = 16;
    private static final Pattern CODE = Pattern.compile("^[A-Z0-9]+(-[A-Z0-9]+)*$");

    private ShelfPlace() {
    }

    public static String clean(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("A shelf place needs a code");
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT).replace(' ', '-');
        while (normalized.contains("--")) {
            normalized = normalized.replace("--", "-");
        }
        while (normalized.startsWith("-")) {
            normalized = normalized.substring(1);
        }
        while (normalized.endsWith("-") && normalized.length() > 1) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        if (normalized.isEmpty() || normalized.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("A shelf place is at most 16 characters");
        }
        if (normalized.contains("RIAL") || normalized.contains("PRICE") || normalized.contains("TOMAN")) {
            throw new IllegalArgumentException("A shelf place is not a price");
        }
        if (!CODE.matcher(normalized).matches()) {
            throw new IllegalArgumentException("A shelf place uses letters, digits, and hyphens");
        }
        return normalized;
    }

    public static boolean changesStock() {
        return false;
    }

    public static boolean isPrice() {
        return false;
    }
}
