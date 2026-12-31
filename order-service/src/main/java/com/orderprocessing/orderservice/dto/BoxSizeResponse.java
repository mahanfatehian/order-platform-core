package com.orderprocessing.orderservice.dto;

import java.time.Instant;
import java.util.UUID;

public record BoxSizeResponse(UUID orderId, String boxSize, String orderStatus, Instant createdAt) {
}
