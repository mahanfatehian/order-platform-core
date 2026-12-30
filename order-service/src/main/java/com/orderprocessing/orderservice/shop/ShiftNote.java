package com.orderprocessing.orderservice.shop;

import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * A shift note is the warehouse handover for one worked day. Storing it does not pack, ship, or charge.
 */
public final class ShiftNote {
    public static final int MAX_LENGTH = 200;
    private static final Pattern CARD_NUMBER = Pattern.compile("\\d{13,19}");

    private ShiftNote() {
    }

    public static LocalDate cleanDate(LocalDate date, LocalDate today) {
        if (date == null || today == null) {
            throw new IllegalArgumentException("A shift note needs a date");
        }
        if (date.isAfter(today)) {
            throw new IllegalArgumentException("A shift note is for today or a day already worked");
        }
        return date;
    }

    public static String clean(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("A shift note needs text");
        }
        String normalized = raw.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ')
                .replaceAll(" +", " ").trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("A shift note needs text");
        }
        if (normalized.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("A shift note is at most 200 characters");
        }
        String withoutSeparators = normalized.replace(" ", "").replace("-", "");
        if (CARD_NUMBER.matcher(withoutSeparators).find()) {
            throw new IllegalArgumentException("A shift note cannot store a card number");
        }
        return normalized;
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
