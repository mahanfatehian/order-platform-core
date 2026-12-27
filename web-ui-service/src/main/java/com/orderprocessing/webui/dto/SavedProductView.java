package com.orderprocessing.webui.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SavedProductView(
        UUID productId,
        String name,
        BigDecimal price,
        boolean active,
        boolean pictured,
        int availableQuantity,
        Instant createdAt
) {
}
