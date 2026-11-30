package com.orderprocessing.webui.dto;

import java.util.UUID;

public record ReturnView(UUID id, UUID orderId, String status, String orderStatus, UUID refundEntryId) {
}
