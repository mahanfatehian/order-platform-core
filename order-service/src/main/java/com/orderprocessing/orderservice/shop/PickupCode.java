package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * A four-digit code the customer shows when collecting a packaged order. It is not a card number.
 */
public final class PickupCode {
    private static final Pattern CARD_NUMBER = Pattern.compile("\\d{13,19}");

    private PickupCode() {
    }

    public static String clean(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new IllegalArgumentException("A pickup code needs four digits");
        }
        String trimmed = raw.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.contains("rial") || lower.contains("price") || lower.contains("toman")) {
            throw new IllegalArgumentException("A pickup code is not a price");
        }
        String digits = trimmed.replace(" ", "").replace("-", "");
        if (CARD_NUMBER.matcher(digits).find()) {
            throw new IllegalArgumentException("A pickup code cannot store a card number");
        }
        if (digits.length() != 4 || !digits.chars().allMatch(Character::isDigit)) {
            throw new IllegalArgumentException("A pickup code is four digits");
        }
        return digits;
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
