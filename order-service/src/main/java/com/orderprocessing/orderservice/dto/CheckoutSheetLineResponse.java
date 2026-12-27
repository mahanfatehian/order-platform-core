package com.orderprocessing.orderservice.dto;

import java.util.List;
import java.util.UUID;

public record CheckoutSheetLineResponse(
        UUID productId,
        String name,
        int quantity,
        long lineRials,
        List<String> problems
) {
}
