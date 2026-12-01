package com.orderprocessing.notificationservice.mail;

public record MailCounts(long sent, long failed) {
    public MailCounts {
        if (sent < 0 || failed < 0) {
            throw new IllegalArgumentException("Mail counts cannot be negative");
        }
    }
}
