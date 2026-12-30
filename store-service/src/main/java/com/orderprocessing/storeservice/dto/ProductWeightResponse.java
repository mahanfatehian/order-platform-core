package com.orderprocessing.storeservice.dto;

import java.util.UUID;

public record ProductWeightResponse(UUID productId, int grams, boolean shown) {
}
