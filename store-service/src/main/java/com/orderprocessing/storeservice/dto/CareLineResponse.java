package com.orderprocessing.storeservice.dto;

import java.util.UUID;

public record CareLineResponse(UUID productId, String line) {
    public CareLineResponse {
        line = line == null ? "" : line;
    }
}
