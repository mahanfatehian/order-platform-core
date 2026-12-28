package com.orderprocessing.storeservice.shop;

import java.util.regex.Pattern;

/**
 * A care line tells a customer how to keep a product. It is not a price and it cannot store a card number.
 */
public final class CareLine {
    public static final int MAX_LENGTH = 200;
    private static final Pattern CARD_NUMBER = Pattern.compile("\\d{13,19}");

    private CareLine() {
    }

    public static String clean(String raw) {
        if (raw == null) {
            return "";
        }
        String normalized = raw.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ')
                .replaceAll(" +", " ").trim();
        if (normalized.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("A care line is at most 200 characters");
        }
        String withoutSeparators = normalized.replace(" ", "").replace("-", "");
        if (CARD_NUMBER.matcher(withoutSeparators).find()) {
            throw new IllegalArgumentException("A care line cannot store a card number");
        }
        return normalized;
    }

    public static boolean changesPrice() {
        return false;
    }
}
