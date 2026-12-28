package com.orderprocessing.storeservice.dto;

import java.time.Instant;
import java.util.UUID;

public record RestockWatchResponse(
        UUID userId,
        UUID productId,
        String name,
        boolean active,
        boolean pictured,
        int availableQuantity,
        Instant createdAt
) {
    public RestockWatchResponse withoutUser() {
        return new RestockWatchResponse(null, productId, name, active, pictured, availableQuantity, createdAt);
    }
}
