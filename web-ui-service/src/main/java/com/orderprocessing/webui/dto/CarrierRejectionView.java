package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record CarrierRejectionView(UUID orderId, String trackingReference, String reason, Instant rejectedAt) {
    public CarrierRejectionView {
        if (orderId == null || trackingReference == null || trackingReference.isBlank()
                || reason == null || reason.isBlank() || rejectedAt == null) {
            throw new IllegalArgumentException("A carrier rejection needs an order, a reference, a reason, and a time");
        }
    }

    public boolean namesAPrice() {
        String lower = reason.toLowerCase();
        return lower.contains("price") || lower.contains("rial");
    }
}
