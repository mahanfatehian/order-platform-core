package com.orderprocessing.orderservice.dto;

import java.time.Instant;
import java.util.UUID;

public record PickupCodeResponse(UUID orderId, String code, String orderStatus, Instant createdAt) {
}
