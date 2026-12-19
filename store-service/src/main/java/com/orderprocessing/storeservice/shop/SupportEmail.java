package com.orderprocessing.storeservice.shop;

public final class SupportEmail {
    private SupportEmail() {
    }

    public static String clean(String raw) {
        if (raw == null) {
            return "";
        }
        String email = raw.trim();
        if (email.isEmpty()) {
            return "";
        }
        int at = email.indexOf('@');
        if (at < 1 || at != email.lastIndexOf('@') || at == email.length() - 1) {
            throw new IllegalArgumentException("Support email must be empty or a single address");
        }
        if (email.contains(" ") || email.contains("://")) {
            throw new IllegalArgumentException("Support email must be empty or a single address");
        }
        return email;
    }
}
