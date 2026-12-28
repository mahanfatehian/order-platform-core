package com.orderprocessing.orderservice.dto;

import java.util.UUID;

public record PackNoteRequest(UUID orderId, String note) {
}
