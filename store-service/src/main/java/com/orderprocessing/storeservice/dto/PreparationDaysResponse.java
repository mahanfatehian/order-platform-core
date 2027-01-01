package com.orderprocessing.storeservice.dto;

import java.util.UUID;

public record PreparationDaysResponse(UUID productId, int days, boolean shown) {
}
