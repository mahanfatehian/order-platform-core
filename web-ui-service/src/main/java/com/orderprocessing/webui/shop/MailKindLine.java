package com.orderprocessing.webui.shop;

public record MailKindLine(String kind, long sent, long failed) {
    public MailKindLine {
        if (kind == null || kind.isBlank()) {
            throw new IllegalArgumentException("A mail kind line needs a kind");
        }
        if (sent < 0 || failed < 0) {
            throw new IllegalArgumentException("A mail kind line cannot be negative");
        }
    }

    public long total() {
        return sent + failed;
    }
}
