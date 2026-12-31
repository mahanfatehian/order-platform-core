package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record PickupCodeView(UUID orderId, String code, String orderStatus, Instant createdAt) {
}
