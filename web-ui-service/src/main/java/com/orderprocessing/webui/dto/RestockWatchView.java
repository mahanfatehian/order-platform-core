package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record RestockWatchView(
        UUID userId,
        UUID productId,
        String name,
        boolean active,
        boolean pictured,
        int availableQuantity,
        Instant createdAt
) {
}
