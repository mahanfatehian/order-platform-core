package com.orderprocessing.webui.shop;

import java.time.Instant;
import java.util.UUID;

public record CarrierRejectionLine(UUID orderId, String trackingReference, String reason, Instant rejectedAt) {
    public CarrierRejectionLine {
        if (orderId == null || trackingReference == null || trackingReference.isBlank() || reason == null || reason.isBlank()
                || rejectedAt == null) {
            throw new IllegalArgumentException("A carrier rejection line needs an order, a reference, a reason, and a time");
        }
    }
}
