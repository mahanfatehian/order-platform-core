package com.orderprocessing.orderservice.dto;

import java.time.Instant;
import java.util.UUID;

public record PackNoteResponse(UUID orderId, String note, String orderStatus, Instant createdAt) {
}
