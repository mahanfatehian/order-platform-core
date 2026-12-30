package com.orderprocessing.storeservice.dto;

import java.util.UUID;

public record ProductWeightRequest(UUID productId, String grams) {
}
