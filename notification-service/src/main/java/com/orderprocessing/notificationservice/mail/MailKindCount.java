package com.orderprocessing.notificationservice.mail;

import com.orderprocessing.notificationservice.model.MailKind;

public record MailKindCount(MailKind kind, long sent, long failed) {
    public MailKindCount {
        if (kind == null) {
            throw new IllegalArgumentException("A mail kind count needs a kind");
        }
        if (sent < 0 || failed < 0) {
            throw new IllegalArgumentException("A mail kind count cannot be negative");
        }
    }

    public long total() {
        return sent + failed;
    }
}
