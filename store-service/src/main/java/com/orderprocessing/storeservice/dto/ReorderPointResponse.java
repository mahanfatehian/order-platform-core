package com.orderprocessing.storeservice.dto;

import java.time.Instant;
import java.util.UUID;

public record ReorderPointResponse(UUID productId, int units, Integer available, Instant updatedAt) {
}
