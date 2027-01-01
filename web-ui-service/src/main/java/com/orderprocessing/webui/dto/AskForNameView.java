package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record AskForNameView(UUID orderId, String name, String orderStatus, Instant createdAt) {
}
