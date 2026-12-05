package com.orderprocessing.webui.shop;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CarrierRejectionDesk(List<CarrierRejectionLine> lines, boolean truncated) {
    public static final int LIMIT = 50;

    public CarrierRejectionDesk {
        lines = lines == null ? List.of() : List.copyOf(lines);
        if (lines.size() > LIMIT) {
            throw new IllegalArgumentException("The carrier rejection desk shows at most " + LIMIT + " rows");
        }
    }

    public boolean empty() {
        return lines.isEmpty();
    }
}

record CarrierRejectionLine(UUID orderId, String trackingReference, String reason, Instant rejectedAt) {
    CarrierRejectionLine {
        if (orderId == null || trackingReference == null || trackingReference.isBlank() || reason == null || reason.isBlank()
                || rejectedAt == null) {
            throw new IllegalArgumentException("A carrier rejection line needs an order, a reference, a reason, and a time");
        }
    }
}
