package com.orderprocessing.notificationservice.mail;

public record MailKindNote(String text) {
    public static final String TEXT = "A kind count has no body and no recipient. Reading it does not retry.";

    public MailKindNote {
        if (!TEXT.equals(text)) {
            throw new IllegalArgumentException("The mail kind note is fixed");
        }
    }

    public static MailKindNote standard() {
        return new MailKindNote(TEXT);
    }
}
