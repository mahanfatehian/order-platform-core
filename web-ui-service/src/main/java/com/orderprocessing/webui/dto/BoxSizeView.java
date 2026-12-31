package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record BoxSizeView(UUID orderId, String boxSize, String orderStatus, Instant createdAt) {
}
