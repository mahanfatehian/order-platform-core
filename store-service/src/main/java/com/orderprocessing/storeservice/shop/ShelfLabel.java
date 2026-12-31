package com.orderprocessing.storeservice.shop;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * A short name printed on a shelf ticket. It is not the selling price and it cannot store a card number.
 */
public final class ShelfLabel {
    public static final int MAX_LENGTH = 32;
    private static final Pattern CARD_NUMBER = Pattern.compile("\\d{13,19}");

    private ShelfLabel() {
    }

    public static String clean(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("A shelf label needs text");
        }
        String normalized = raw.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ')
                .replaceAll(" +", " ").trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("A shelf label needs text");
        }
        if (normalized.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("A shelf label is at most 32 characters");
        }
        String lower = normalized.toLowerCase(Locale.ROOT);
        if (lower.contains("rial") || lower.contains("price") || lower.contains("toman")) {
            throw new IllegalArgumentException("A shelf label is not a price");
        }
        String withoutSeparators = normalized.replace(" ", "").replace("-", "");
        if (CARD_NUMBER.matcher(withoutSeparators).find()) {
            throw new IllegalArgumentException("A shelf label cannot store a card number");
        }
        return normalized;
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
