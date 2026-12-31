package com.orderprocessing.orderservice.dto;

import java.util.UUID;

public record BoxSizeRequest(UUID orderId, String boxSize) {
}
