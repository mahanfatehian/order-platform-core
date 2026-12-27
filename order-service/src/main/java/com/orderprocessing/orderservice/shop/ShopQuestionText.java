package com.orderprocessing.orderservice.shop;

public final class ShopQuestionText {
    public static final int MAX_SUBJECT = 80;
    public static final int MAX_BODY = 1000;
    public static final int MAX_REPLY = 1000;
    public static final int MAX_TOKEN = 80;

    private ShopQuestionText() {
    }

    public static String subject(String raw) {
        return clean(raw, MAX_SUBJECT, "A question needs a subject");
    }

    public static String body(String raw) {
        return clean(raw, MAX_BODY, "A question needs a body");
    }

    public static String reply(String raw) {
        return clean(raw, MAX_REPLY, "A reply needs text");
    }

    public static String token(String raw) {
        return clean(raw, MAX_TOKEN, "A question needs a client token");
    }

    public static boolean affectsMoney() {
        return false;
    }

    private static String clean(String raw, int max, String requiredMessage) {
        String value = raw == null ? "" : raw.trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(requiredMessage);
        }
        if (value.length() > max) {
            throw new IllegalArgumentException(requiredMessage + " of at most " + max + " characters");
        }
        return value;
    }
}
