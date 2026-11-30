package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record ReturnQueueView(UUID id, UUID orderId, Instant requestedAt, String orderStatus) {
}
