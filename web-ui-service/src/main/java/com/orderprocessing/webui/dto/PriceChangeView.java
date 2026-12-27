package com.orderprocessing.webui.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PriceChangeView(UUID id, UUID productId, BigDecimal oldPrice, BigDecimal newPrice, Instant changedAt) {
}
