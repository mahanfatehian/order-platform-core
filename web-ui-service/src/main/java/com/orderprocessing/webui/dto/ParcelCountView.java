package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record ParcelCountView(UUID orderId, int pieces, String orderStatus, Instant createdAt) {
}
