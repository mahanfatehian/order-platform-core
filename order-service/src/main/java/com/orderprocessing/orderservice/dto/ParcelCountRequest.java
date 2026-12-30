package com.orderprocessing.orderservice.dto;

import java.util.UUID;

public record ParcelCountRequest(UUID orderId, Integer pieces) {
}
