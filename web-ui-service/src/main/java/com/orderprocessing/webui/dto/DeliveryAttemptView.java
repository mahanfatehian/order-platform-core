package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record DeliveryAttemptView(
        UUID id,
        UUID orderId,
        String reason,
        String orderStatus,
        Instant createdAt
) {
}
