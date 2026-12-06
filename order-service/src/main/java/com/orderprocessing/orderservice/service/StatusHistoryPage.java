package com.orderprocessing.orderservice.service;

import java.util.List;

public record StatusHistoryPage(List<StatusHistoryView> rows, boolean truncated) {
    public static final int LIMIT = 50;

    public StatusHistoryPage {
        rows = rows == null ? List.of() : List.copyOf(rows);
        if (rows.size() > LIMIT) {
            throw new IllegalArgumentException("A status history page cannot hold more than " + LIMIT + " rows");
        }
    }
}
