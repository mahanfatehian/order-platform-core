package com.orderprocessing.orderservice.dto;

import java.time.Instant;
import java.util.UUID;

public record AskForNameResponse(UUID orderId, String name, String orderStatus, Instant createdAt) {
}
