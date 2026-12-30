package com.orderprocessing.webui.dto;

import java.util.UUID;

public record ProductWeightView(UUID productId, int grams, boolean shown) {
}
