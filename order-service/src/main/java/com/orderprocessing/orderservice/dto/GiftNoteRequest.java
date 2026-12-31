package com.orderprocessing.orderservice.dto;

import java.util.UUID;

public record GiftNoteRequest(UUID orderId, String note) {
}
