package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record PackNoteView(UUID orderId, String note, String orderStatus, Instant createdAt) {
}
