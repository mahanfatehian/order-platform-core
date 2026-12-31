package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record GiftNoteView(
        UUID id, UUID orderId, UUID customerId, String note, String orderStatus, Instant createdAt) {
}
