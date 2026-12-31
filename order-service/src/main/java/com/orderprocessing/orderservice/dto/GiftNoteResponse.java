package com.orderprocessing.orderservice.dto;

import java.time.Instant;
import java.util.UUID;

public record GiftNoteResponse(
        UUID id, UUID orderId, UUID customerId, String note, String orderStatus, Instant createdAt) {
}
