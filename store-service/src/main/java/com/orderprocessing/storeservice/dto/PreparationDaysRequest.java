package com.orderprocessing.storeservice.dto;

import java.util.UUID;

public record PreparationDaysRequest(UUID productId, String days) {
}
