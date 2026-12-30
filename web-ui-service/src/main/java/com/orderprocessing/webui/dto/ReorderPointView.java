package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record ReorderPointView(UUID productId, int units, Integer available, Instant updatedAt) {
}
