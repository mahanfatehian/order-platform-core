package com.orderprocessing.orderservice.tax;

import java.util.List;

public record InvoiceCopyPage(List<InvoiceCopy> copies, boolean truncated) {
    public static final int LIMIT = 50;

    public InvoiceCopyPage {
        copies = copies == null ? List.of() : List.copyOf(copies);
        if (copies.size() > LIMIT) {
            throw new IllegalArgumentException("An invoice copy page cannot hold more than " + LIMIT + " rows");
        }
    }

    public int size() {
        return copies.size();
    }
}
