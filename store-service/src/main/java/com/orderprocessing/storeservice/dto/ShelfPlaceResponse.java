package com.orderprocessing.storeservice.dto;

import java.time.Instant;
import java.util.UUID;

public record ShelfPlaceResponse(UUID productId, String name, String code, Instant updatedAt) {
}
