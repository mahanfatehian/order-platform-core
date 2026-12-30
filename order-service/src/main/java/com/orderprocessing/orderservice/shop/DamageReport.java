package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;

import java.util.regex.Pattern;

/**
 * A damage report says a delivered order arrived damaged. Filing it does not refund.
 */
public final class DamageReport {
    public static final int MAX_LENGTH = 180;
    private static final Pattern CARD_NUMBER = Pattern.compile("\\d{13,19}");

    private DamageReport() {
    }

    public static String clean(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("A damage report needs a reason");
        }
        String normalized = raw.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ')
                .replaceAll(" +", " ").trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("A damage report needs a reason");
        }
        if (normalized.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("A damage report is at most 180 characters");
        }
        String withoutSeparators = normalized.replace(" ", "").replace("-", "");
        if (CARD_NUMBER.matcher(withoutSeparators).find()) {
            throw new IllegalArgumentException("A damage report cannot store a card number");
        }
        return normalized;
    }

    public static boolean canReport(Order.Status status) {
        return status == Order.Status.DELIVERED;
    }

    public static boolean refunds() {
        return false;
    }

    public static boolean changesStatus() {
        return false;
    }
}
