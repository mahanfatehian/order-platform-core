package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * A short building code the customer leaves on a confirmed order. It is not a card and it does not ship.
 */
public final class DoorCode {
    private static final Pattern CARD_NUMBER = Pattern.compile("\\d{13,19}");
    private static final Pattern CODE = Pattern.compile("[A-Z0-9]{2,8}");

    private DoorCode() {
    }

    public static String clean(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("A door code needs letters or digits");
        }
        String trimmed = raw.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.contains("rial") || lower.contains("price") || lower.contains("toman")) {
            throw new IllegalArgumentException("A door code is not a price");
        }
        String compact = trimmed.replace(" ", "").replace("-", "").toUpperCase(Locale.ROOT);
        if (CARD_NUMBER.matcher(compact).find()) {
            throw new IllegalArgumentException("A door code cannot store a card number");
        }
        if (!CODE.matcher(compact).matches()) {
            throw new IllegalArgumentException("A door code is 2 to 8 letters or digits");
        }
        return compact;
    }

    public static boolean canStore(Order.Status status) {
        return status == Order.Status.CONFIRMED;
    }

    public static boolean ships() {
        return false;
    }

    public static boolean affectsWallet() {
        return false;
    }
}
