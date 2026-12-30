package com.orderprocessing.orderservice.dto;

import java.time.Instant;
import java.util.UUID;

public record DamageReportResponse(
        UUID id, UUID orderId, UUID customerId, String reason, String orderStatus, Instant createdAt) {
}
