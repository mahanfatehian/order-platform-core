package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * The name delivery should ask for at a shipped order. It is not a card and it does not deliver.
 */
public final class AskForName {
    public static final int MAX_LENGTH = 40;
    private static final Pattern CARD_NUMBER = Pattern.compile("\\d{13,19}");

    private AskForName() {
    }

    public static String clean(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("An ask-for name needs letters");
        }
        String normalized = raw.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ')
                .replaceAll(" +", " ").trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("An ask-for name needs letters");
        }
        String lower = normalized.toLowerCase(Locale.ROOT);
        if (lower.contains("rial") || lower.contains("price") || lower.contains("toman")) {
            throw new IllegalArgumentException("An ask-for name is not a price");
        }
        String digits = normalized.replace(" ", "");
        if (CARD_NUMBER.matcher(digits).find() || digits.chars().anyMatch(Character::isDigit)) {
            throw new IllegalArgumentException("An ask-for name cannot store a card number");
        }
        if (normalized.length() > MAX_LENGTH || normalized.length() < 2
                || !normalized.chars().allMatch(ch -> Character.isLetter(ch) || ch == ' ')) {
            throw new IllegalArgumentException("An ask-for name is 2 to 40 letters");
        }
        return normalized;
    }

    public static boolean canStore(Order.Status status) {
        return status == Order.Status.SHIPPED;
    }

    public static boolean delivers() {
        return false;
    }

    public static boolean charges() {
        return false;
    }
}
