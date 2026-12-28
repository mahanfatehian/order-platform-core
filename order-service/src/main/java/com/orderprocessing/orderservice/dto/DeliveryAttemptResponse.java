package com.orderprocessing.orderservice.dto;

import java.time.Instant;
import java.util.UUID;

public record DeliveryAttemptResponse(
        UUID id,
        UUID orderId,
        String reason,
        String orderStatus,
        Instant createdAt
) {
}
