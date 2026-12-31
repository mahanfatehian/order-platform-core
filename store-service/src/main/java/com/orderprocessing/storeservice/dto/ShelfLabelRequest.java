package com.orderprocessing.storeservice.dto;

import java.util.UUID;

public record ShelfLabelRequest(UUID productId, String label) {
}
