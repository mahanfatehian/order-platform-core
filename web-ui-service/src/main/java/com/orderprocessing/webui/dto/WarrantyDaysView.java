package com.orderprocessing.webui.dto;

import java.util.UUID;

public record WarrantyDaysView(UUID productId, int days, boolean shown) {
}
