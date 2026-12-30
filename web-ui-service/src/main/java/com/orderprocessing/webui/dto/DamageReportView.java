package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record DamageReportView(
        UUID id, UUID orderId, UUID customerId, String reason, String orderStatus, Instant createdAt) {
}
