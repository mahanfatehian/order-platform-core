package com.orderprocessing.webui.dto;

import java.util.List;

public record StatusHistoryPageView(List<StatusHistoryView> rows, boolean truncated) {
    public StatusHistoryPageView {
        rows = rows == null ? List.of() : List.copyOf(rows);
    }

    public static StatusHistoryPageView empty() {
        return new StatusHistoryPageView(List.of(), false);
    }
}
