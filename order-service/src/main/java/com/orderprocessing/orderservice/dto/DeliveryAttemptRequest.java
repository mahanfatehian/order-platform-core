package com.orderprocessing.orderservice.dto;

import java.util.UUID;

public record DeliveryAttemptRequest(UUID orderId, String reason) {
}
