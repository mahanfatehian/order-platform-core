package com.orderprocessing.orderservice.dto;

import java.util.UUID;

public record ReconciliationRow(UUID holdId, UUID orderId, String orderStatus, String label) {
}
