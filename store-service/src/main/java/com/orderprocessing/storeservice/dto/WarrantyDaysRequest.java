package com.orderprocessing.storeservice.dto;

import java.util.UUID;

public record WarrantyDaysRequest(UUID productId, String days) {
}
