package com.orderprocessing.notificationservice.mail;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class InternalApiKey {
    private InternalApiKey() {
    }

    public static boolean matches(String expected, String provided) {
        if (expected == null || expected.isBlank()) {
            return false;
        }
        return MessageDigest.isEqual(digest(expected), digest(provided == null ? "" : provided));
    }

    private static byte[] digest(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is required to compare the internal API key", ex);
        }
    }
}
