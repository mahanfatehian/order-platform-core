package com.orderprocessing.orderservice.dto;

import java.util.UUID;

public record AskForNameRequest(UUID orderId, String name) {
}
