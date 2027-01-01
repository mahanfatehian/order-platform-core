package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record DoorCodeView(
        UUID id, UUID orderId, UUID customerId, String code, String orderStatus, Instant createdAt) {
}
