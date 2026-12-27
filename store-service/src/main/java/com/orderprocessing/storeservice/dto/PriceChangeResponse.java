package com.orderprocessing.storeservice.dto;

import com.orderprocessing.storeservice.model.PriceChange;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PriceChangeResponse(UUID id, UUID productId, BigDecimal oldPrice, BigDecimal newPrice, Instant changedAt) {
    public static PriceChangeResponse from(PriceChange change) {
        return new PriceChangeResponse(change.getId(), change.getProductId(), change.getOldPrice(),
                change.getNewPrice(), change.getChangedAt());
    }
}
