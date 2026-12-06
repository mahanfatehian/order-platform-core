package com.orderprocessing.webui.dto;

import java.util.List;

public record InvoiceCopyPageView(List<InvoiceCopyView> copies, boolean truncated) {
    public InvoiceCopyPageView {
        copies = copies == null ? List.of() : List.copyOf(copies);
    }

    public static InvoiceCopyPageView empty() {
        return new InvoiceCopyPageView(List.of(), false);
    }
}
