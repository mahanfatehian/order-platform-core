package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record OpenHoldView(
        UUID id,
        long amount,
        String currency,
        UUID orderId,
        Instant createdAt
) {
    public String label() {
        return "Unavailable, not spent";
    }

    public boolean spent() {
        return false;
    }
}
