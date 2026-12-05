package com.orderprocessing.orderservice.tax;

public record InvoiceCopyNote(String text) {
    public static final String TEXT = "A copy repeats stored rials. It does not issue, file, or name a tax authority.";

    public InvoiceCopyNote {
        if (!TEXT.equals(text)) {
            throw new IllegalArgumentException("The invoice copy note is fixed");
        }
    }

    public static InvoiceCopyNote standard() {
        return new InvoiceCopyNote(TEXT);
    }
}
