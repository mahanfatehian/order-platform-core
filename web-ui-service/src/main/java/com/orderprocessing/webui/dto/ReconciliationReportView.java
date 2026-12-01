package com.orderprocessing.webui.dto;

import java.util.List;

public record ReconciliationReportView(List<ReconciliationRowView> rows) {
    public ReconciliationReportView {
        rows = rows == null ? List.of() : List.copyOf(rows);
    }
}
