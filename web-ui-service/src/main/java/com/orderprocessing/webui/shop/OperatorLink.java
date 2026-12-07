package com.orderprocessing.webui.shop;

public record OperatorLink(String path, String label, String rule) {
    public OperatorLink {
        if (path == null || !path.startsWith("/") || path.contains(" ")) {
            throw new IllegalArgumentException("An operator link needs a root path");
        }
        if (label == null || label.isBlank() || rule == null || rule.isBlank()) {
            throw new IllegalArgumentException("An operator link needs a label and a rule");
        }
        if (claimsLaunch(label) || claimsLaunch(rule) || path.toLowerCase().contains("paid")) {
            throw new IllegalArgumentException("An operator link does not claim a launch or a paid status");
        }
    }

    private static boolean claimsLaunch(String value) {
        String lower = value.toLowerCase();
        return lower.contains("now live") || lower.contains("launched") || lower.contains("open to the public");
    }
}
