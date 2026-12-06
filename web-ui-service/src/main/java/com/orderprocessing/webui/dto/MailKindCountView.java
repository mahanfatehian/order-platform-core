package com.orderprocessing.webui.dto;

public record MailKindCountView(String kind, long sent, long failed) {
    public MailKindCountView {
        if (kind == null || kind.isBlank()) {
            throw new IllegalArgumentException("A mail kind count needs a kind");
        }
        if (sent < 0 || failed < 0) {
            throw new IllegalArgumentException("A mail kind count cannot be negative");
        }
    }
}
