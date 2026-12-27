package com.orderprocessing.storeservice.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record SavedProductResponse(
        UUID productId,
        String name,
        BigDecimal price,
        boolean active,
        boolean pictured,
        int availableQuantity,
        Instant createdAt,
        boolean canCart
) {
}
