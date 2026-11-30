package com.orderprocessing.orderservice.dto;

import java.time.Instant;
import java.util.UUID;

public record ReturnQueueRow(UUID id, UUID orderId, Instant requestedAt, String orderStatus) {
}
