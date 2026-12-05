package com.orderprocessing.webui.shop;

import java.util.List;

public record InvoiceCopyDesk(List<InvoiceCopyLine> lines, boolean truncated) {
    public static final int LIMIT = 50;

    public InvoiceCopyDesk {
        lines = lines == null ? List.of() : List.copyOf(lines);
        if (lines.size() > LIMIT) {
            throw new IllegalArgumentException("The invoice copy desk shows at most " + LIMIT + " rows");
        }
    }

    public boolean empty() {
        return lines.isEmpty();
    }
}
