package com.orderprocessing.webui.shop;

public record DeskLabel(String page, String empty) {
    public DeskLabel {
        if (page == null || page.isBlank() || empty == null || empty.isBlank()) {
            throw new IllegalArgumentException("A desk label needs a page and an empty line");
        }
    }

    public static DeskLabel invoices() {
        return new DeskLabel("Invoice copies", "No invoice copy has been stored.");
    }

    public static DeskLabel rejections() {
        return new DeskLabel("Carrier rejections", "No carrier rejection has been stored.");
    }

    public static DeskLabel kinds() {
        return new DeskLabel("Mail kinds", "No mail kind count has been stored.");
    }
}
