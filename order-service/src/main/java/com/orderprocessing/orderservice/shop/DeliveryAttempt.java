package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;

import java.util.regex.Pattern;

/**
 * A delivery attempt records why a shipped order was not handed over.
 * Recording it does not deliver, fail, or charge.
 */
public final class DeliveryAttempt {
    public static final int MAX_LENGTH = 160;
    public static final int MAX_ATTEMPTS = 3;
    private static final Pattern CARD_NUMBER = Pattern.compile("\\d{13,19}");

    private DeliveryAttempt() {
    }

    public static String clean(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("A delivery attempt needs a reason");
        }
        String normalized = raw.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ')
                .replaceAll(" +", " ").trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("A delivery attempt needs a reason");
        }
        if (normalized.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("A delivery attempt is at most 160 characters");
        }
        String withoutSeparators = normalized.replace(" ", "").replace("-", "");
        if (CARD_NUMBER.matcher(withoutSeparators).find()) {
            throw new IllegalArgumentException("A delivery attempt cannot store a card number");
        }
        return normalized;
    }

    public static boolean canRecord(Order.Status status) {
        return status == Order.Status.SHIPPED;
    }

    public static boolean roomForAnother(int alreadyRecorded) {
        return alreadyRecorded >= 0 && alreadyRecorded < MAX_ATTEMPTS;
    }

    public static boolean changesStatus() {
        return false;
    }

    public static boolean affectsWallet() {
        return false;
    }
}
