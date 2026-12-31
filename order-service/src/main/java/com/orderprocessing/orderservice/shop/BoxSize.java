package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;

import java.util.Locale;

/**
 * The box a packaged order was packed into. Recording it does not ship or charge.
 */
public final class BoxSize {
    public static final String SMALL = "SMALL";
    public static final String MEDIUM = "MEDIUM";
    public static final String LARGE = "LARGE";

    private BoxSize() {
    }

    public static String clean(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("A box size needs a name");
        }
        String trimmed = raw.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.contains("rial") || lower.contains("price") || lower.contains("toman")) {
            throw new IllegalArgumentException("A box size is not a price");
        }
        String name = trimmed.toUpperCase(Locale.ROOT);
        if (!name.equals(SMALL) && !name.equals(MEDIUM) && !name.equals(LARGE)) {
            throw new IllegalArgumentException("A box size is small, medium, or large");
        }
        return name;
    }

    public static boolean canStore(Order.Status status) {
        return status == Order.Status.PACKAGED;
    }

    public static boolean ships() {
        return false;
    }

    public static boolean affectsWallet() {
        return false;
    }
}
