package com.orderprocessing.orderservice.dto;

import java.util.UUID;

public record DamageReportRequest(UUID orderId, String reason) {
}
