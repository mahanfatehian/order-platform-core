package com.orderprocessing.orderservice.carrier;

import java.time.Instant;
import java.util.UUID;

public record CarrierRejection(UUID orderId, String trackingReference, String reason, Instant rejectedAt) {
    public CarrierRejection {
        if (orderId == null) {
            throw new IllegalArgumentException("A carrier rejection needs an order");
        }
        trackingReference = trackingReference == null ? "" : trackingReference.trim();
        if (trackingReference.isEmpty() || trackingReference.length() > 100) {
            throw new IllegalArgumentException("A carrier rejection needs a tracking reference of 1 to 100 characters");
        }
        reason = reason == null ? "" : reason.trim();
        if (reason.isEmpty() || reason.length() > 200) {
            throw new IllegalArgumentException("A carrier rejection needs a reason of 1 to 200 characters");
        }
        if (rejectedAt == null) {
            throw new IllegalArgumentException("A carrier rejection needs a time");
        }
    }
}
