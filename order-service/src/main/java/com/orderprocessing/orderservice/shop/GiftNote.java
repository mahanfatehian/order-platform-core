package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;

import java.util.regex.Pattern;

/**
 * A short note the customer wants packed with a confirmed order. Storing it does not charge.
 */
public final class GiftNote {
    public static final int MAX_LENGTH = 160;
    private static final Pattern CARD_NUMBER = Pattern.compile("\\d{13,19}");

    private GiftNote() {
    }

    public static String clean(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("A gift note needs text");
        }
        String normalized = raw.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ')
                .replaceAll(" +", " ").trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("A gift note needs text");
        }
        if (normalized.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("A gift note is at most 160 characters");
        }
        String withoutSeparators = normalized.replace(" ", "").replace("-", "");
        if (CARD_NUMBER.matcher(withoutSeparators).find()) {
            throw new IllegalArgumentException("A gift note cannot store a card number");
        }
        return normalized;
    }

    public static boolean canStore(Order.Status status) {
        return status == Order.Status.CONFIRMED;
    }

    public static boolean charges() {
        return false;
    }

    public static boolean changesStatus() {
        return false;
    }
}
