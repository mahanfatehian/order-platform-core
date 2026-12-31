package com.orderprocessing.storeservice.dto;

import java.util.UUID;

public record ShelfLabelResponse(UUID productId, String label, boolean shown) {
}
