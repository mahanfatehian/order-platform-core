package com.orderprocessing.orderservice.service;

import java.time.Instant;
import java.util.UUID;

public record StatusHistoryView(UUID orderId, String fromStatus, String toStatus, String actorRole, Instant recordedAt) {
    public StatusHistoryView {
        if (orderId == null || toStatus == null || toStatus.isBlank() || recordedAt == null) {
            throw new IllegalArgumentException("A status history row needs an order, a destination status, and a time");
        }
        fromStatus = fromStatus == null ? "" : fromStatus;
        actorRole = actorRole == null || actorRole.isBlank() ? "SYSTEM" : actorRole;
    }
}
