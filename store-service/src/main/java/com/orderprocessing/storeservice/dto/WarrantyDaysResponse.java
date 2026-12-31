package com.orderprocessing.storeservice.dto;

import java.util.UUID;

public record WarrantyDaysResponse(UUID productId, int days, boolean shown) {
}
