package com.orderprocessing.webui.shop;

public record OperatorNotice(String title, String body) {
    public OperatorNotice {
        title = required(title, "title");
        body = required(body, "body");
        if (claimsLaunch(title) || claimsLaunch(body)) {
            throw new IllegalArgumentException("An operator notice does not claim a launch");
        }
    }

    private static String required(String value, String name) {
        if (value == null || value.isBlank() || value.length() > 180) {
            throw new IllegalArgumentException("An operator notice needs a " + name + " of 1 to 180 characters");
        }
        return value.trim();
    }

    private static boolean claimsLaunch(String value) {
        String lower = value.toLowerCase();
        return lower.contains("now live") || lower.contains("launched") || lower.contains("open to the public");
    }
}
