package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record StatusHistoryView(UUID orderId, String fromStatus, String toStatus, String actorRole, Instant recordedAt) {
}
