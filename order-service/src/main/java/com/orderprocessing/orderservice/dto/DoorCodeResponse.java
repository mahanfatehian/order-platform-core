package com.orderprocessing.orderservice.dto;

import java.time.Instant;
import java.util.UUID;

public record DoorCodeResponse(
        UUID id, UUID orderId, UUID customerId, String code, String orderStatus, Instant createdAt) {
}
