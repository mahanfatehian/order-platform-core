package com.orderprocessing.orderservice.dto;

import java.util.UUID;

public record DoorCodeRequest(UUID orderId, String code) {
}
