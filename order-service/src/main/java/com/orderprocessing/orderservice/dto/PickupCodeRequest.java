package com.orderprocessing.orderservice.dto;

import java.util.UUID;

public record PickupCodeRequest(UUID orderId, String code) {
}
