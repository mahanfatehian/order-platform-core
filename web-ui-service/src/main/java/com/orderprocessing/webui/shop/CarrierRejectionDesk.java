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
