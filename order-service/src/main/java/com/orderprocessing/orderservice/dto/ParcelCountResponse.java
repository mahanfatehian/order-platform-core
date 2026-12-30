package com.orderprocessing.orderservice.dto;

import java.time.Instant;
import java.util.UUID;

public record ParcelCountResponse(UUID orderId, int pieces, String orderStatus, Instant createdAt) {
}
