package com.orderprocessing.orderservice.sheet;

import java.util.regex.Pattern;

/**
 * A courier note is text for the handoff. Storing it never changes a price, a hold, or the stock.
 */
public final class CourierNote {
    public static final int MAX_LENGTH = 240;
    private static final Pattern CARD_NUMBER = Pattern.compile("\\d{13,19}");

    private CourierNote() {
    }

    public static String clean(String raw) {
        if (raw == null) {
            return "";
        }
        String normalized = raw.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ')
                .replaceAll(" +", " ").trim();
        if (normalized.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("A courier note is at most 240 characters");
        }
        String withoutSeparators = normalized.replace(" ", "").replace("-", "");
        if (CARD_NUMBER.matcher(withoutSeparators).find()) {
            throw new IllegalArgumentException("A courier note cannot store a card number");
        }
        return normalized;
    }

    public static boolean affectsPrice() {
        return false;
    }
}
