package com.orderprocessing.webui.dto;

import java.util.UUID;

public record ReconciliationRowView(UUID holdId, UUID orderId, String orderStatus, String label) {
}
