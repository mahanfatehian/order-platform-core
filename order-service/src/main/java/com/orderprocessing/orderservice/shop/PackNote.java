package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;

import java.util.regex.Pattern;

/**
 * A pack note is text for the person packing a box. Storing it does not pack, ship, or charge.
 */
public final class PackNote {
    public static final int MAX_LENGTH = 240;
    private static final Pattern CARD_NUMBER = Pattern.compile("\\d{13,19}");

    private PackNote() {
    }

    public static String clean(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("A pack note needs text");
        }
        String normalized = raw.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ')
                .replaceAll(" +", " ").trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("A pack note needs text");
        }
        if (normalized.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("A pack note is at most 240 characters");
        }
        String withoutSeparators = normalized.replace(" ", "").replace("-", "");
        if (CARD_NUMBER.matcher(withoutSeparators).find()) {
            throw new IllegalArgumentException("A pack note cannot store a card number");
        }
        return normalized;
    }

    public static boolean canStore(Order.Status status) {
        return status == Order.Status.CONFIRMED || status == Order.Status.PACKAGED;
    }

    public static boolean packs() {
        return false;
    }

    public static boolean ships() {
        return false;
    }

    public static boolean affectsWallet() {
        return false;
    }
}
