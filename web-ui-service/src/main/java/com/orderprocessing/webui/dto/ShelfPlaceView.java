package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record ShelfPlaceView(UUID productId, String name, String code, Instant updatedAt) {
}
