package com.orderprocessing.orderservice.dto;

import java.util.List;

public record ReconciliationReport(List<ReconciliationRow> rows) {
    public ReconciliationReport {
        rows = rows == null ? List.of() : List.copyOf(rows);
    }
}
