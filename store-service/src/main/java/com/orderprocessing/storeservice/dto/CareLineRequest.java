package com.orderprocessing.storeservice.dto;

import java.util.UUID;

public record CareLineRequest(UUID productId, String line) {
}
